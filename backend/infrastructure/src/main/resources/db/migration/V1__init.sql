-- Mini Banking: schema V1.
-- Source: SRS (requirements), ADR-001 .. ADR-004.
-- Rules of the schema: money is BIGINT minor units; the ledger and the audit trail are append-only;
-- the database itself rejects invalid values (CHECK) so that the tests can try to break it directly.

-- customers and credentials
CREATE TABLE customers (
    id                   UUID PRIMARY KEY,
    phone                VARCHAR(20)  NOT NULL UNIQUE,          -- international format, e.g. +77001234567 (REQ-011)
    password_hash        TEXT         NOT NULL,                 -- salted hash, never plain text (REQ-072)
    failed_login_count   INT          NOT NULL DEFAULT 0 CHECK (failed_login_count >= 0),
    login_locked_until   TIMESTAMPTZ,                           -- REQ-002
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE pin_credentials (
    customer_id      UUID PRIMARY KEY REFERENCES customers (id),
    pin_hash         TEXT        NOT NULL,                      -- salted hash (REQ-072)
    failed_attempts  INT         NOT NULL DEFAULT 0 CHECK (failed_attempts >= 0),
    locked_until     TIMESTAMPTZ,                               -- REQ-006; the lock survives a restart (ADR-003)
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- accounts (ADR-004)
CREATE TABLE accounts (
    id              UUID PRIMARY KEY,
    customer_id     UUID REFERENCES customers (id),             -- NULL for technical accounts
    account_number  VARCHAR(34) NOT NULL UNIQUE,
    account_type    VARCHAR(10) NOT NULL CHECK (account_type IN ('CUSTOMER', 'SYSTEM')),
    currency        CHAR(3)     NOT NULL CHECK (currency ~ '^[A-Z]{3}$'),
    balance_minor   BIGINT      NOT NULL DEFAULT 0,             -- materialized balance, reconciled with the ledger (INV-2)
    version         BIGINT      NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT customer_account_has_owner CHECK (account_type = 'SYSTEM' OR customer_id IS NOT NULL),
    -- REQ-035: a customer account is never negative; technical accounts (SYSTEM_FUNDING) may be.
    CONSTRAINT customer_balance_not_negative CHECK (account_type = 'SYSTEM' OR balance_minor >= 0)
);
CREATE INDEX accounts_customer_idx ON accounts (customer_id);

-- transfers (ADR-001)
CREATE TABLE transfers (
    id                  UUID PRIMARY KEY,
    customer_id         UUID        NOT NULL REFERENCES customers (id),   -- the initiator of the transfer
    from_account_id     UUID        NOT NULL REFERENCES accounts (id),
    to_account_id       UUID        NOT NULL REFERENCES accounts (id),
    amount_minor        BIGINT      NOT NULL CHECK (amount_minor > 0),
    currency            CHAR(3)     NOT NULL CHECK (currency ~ '^[A-Z]{3}$'),
    note                VARCHAR(140),                           -- REQ-012, P-06
    status              VARCHAR(12) NOT NULL CHECK (status IN
                        ('CREATED', 'AWAITING_PIN', 'PENDING', 'COMPLETED', 'FAILED', 'CANCELED')),
    failure_reason      VARCHAR(20) CHECK (failure_reason IN
                        ('INSUFFICIENT_FUNDS', 'PIN_LOCKED', 'EXPIRED', 'SYSTEM_ERROR')),
    core_sync_status    VARCHAR(10) NOT NULL DEFAULT 'NOT_SYNCED' CHECK (core_sync_status IN
                        ('NOT_SYNCED', 'RETRYING', 'SYNCED', 'FAILED')),   -- REQ-053
    core_sync_attempts  INT         NOT NULL DEFAULT 0 CHECK (core_sync_attempts >= 0),
    version             BIGINT      NOT NULL DEFAULT 0,          -- conditional updates by status and version (REQ-019)
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT transfer_not_to_itself CHECK (from_account_id <> to_account_id)
);
CREATE INDEX transfers_from_idx   ON transfers (from_account_id, created_at DESC, id DESC);   -- history SENT
CREATE INDEX transfers_to_idx     ON transfers (to_account_id, created_at DESC, id DESC);     -- history RECEIVED
CREATE INDEX transfers_status_idx ON transfers (status, updated_at);                           -- recovery, expiry

CREATE TABLE transfer_events (                                  -- audit trail (REQ-028)
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transfer_id  UUID        NOT NULL REFERENCES transfers (id),
    seq          INT         NOT NULL CHECK (seq > 0),
    from_status  VARCHAR(12),                                   -- NULL for the first event
    to_status    VARCHAR(12) NOT NULL,
    amount_minor BIGINT      NOT NULL,
    source       VARCHAR(10) NOT NULL CHECK (source IN ('API', 'RECOVERY', 'EXPIRY', 'SYSTEM')),
    details      JSONB,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (transfer_id, seq)
);

-- ledger (ADR-002)
-- A journal entry is one business operation recorded in the ledger. A transfer is a customer order;
-- an opening balance is not, so it is a journal entry of its own kind and never a transfer.
CREATE TABLE journal_entries (
    id           UUID PRIMARY KEY,
    kind         VARCHAR(20) NOT NULL CHECK (kind IN ('TRANSFER', 'OPENING_BALANCE', 'FEE', 'ADJUSTMENT')),
    transfer_id  UUID UNIQUE REFERENCES transfers (id),          -- at most one journal entry per transfer (ADR-001)
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- exactly the kind TRANSFER refers to a transfer
    CONSTRAINT journal_transfer_reference CHECK ((kind = 'TRANSFER') = (transfer_id IS NOT NULL))
);

CREATE TABLE ledger_entries (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    journal_id   UUID        NOT NULL REFERENCES journal_entries (id),
    account_id   UUID        NOT NULL REFERENCES accounts (id),
    entry_type   VARCHAR(6)  NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    amount       BIGINT      NOT NULL CHECK (amount > 0),        -- INV-4: always positive, the direction is entry_type
    currency     CHAR(3)     NOT NULL CHECK (currency ~ '^[A-Z]{3}$'),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- one entry of each kind per journal entry and account (ADR-001)
    UNIQUE (journal_id, account_id, entry_type)
);
CREATE INDEX ledger_entries_account_idx ON ledger_entries (account_id);


-- idempotency (ADR-003)
CREATE TABLE idempotency_keys (
    customer_id      UUID         NOT NULL REFERENCES customers (id),
    idem_key         VARCHAR(255) NOT NULL CHECK (length(idem_key) >= 1),
    request_hash     CHAR(64)     NOT NULL,                      -- a different request with the same key is rejected (REQ-039)
    transfer_id      UUID REFERENCES transfers (id),
    response_status  INT,
    response_body    JSONB,
    recovery_point   VARCHAR(30),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    expires_at       TIMESTAMPTZ  NOT NULL,                      -- 24 hours (REQ-042)
    PRIMARY KEY (customer_id, idem_key)                          -- the unique constraint decides the race (REQ-040)
);
CREATE INDEX idempotency_keys_expires_idx ON idempotency_keys (expires_at);

-- events
CREATE TABLE outbox_events (
    id            UUID PRIMARY KEY,                              -- becomes eventId in the message (REQ-049)
    aggregate_id  UUID        NOT NULL REFERENCES transfers (id),
    event_type    VARCHAR(30) NOT NULL CHECK (event_type IN ('TransferCompleted', 'TransferFailed')),
    payload       JSONB       NOT NULL,
    status        VARCHAR(10) NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'PUBLISHED')),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at  TIMESTAMPTZ,
    UNIQUE (aggregate_id, event_type)                            -- one outcome event per transfer (REQ-048)
);
CREATE INDEX outbox_events_new_idx ON outbox_events (created_at) WHERE status = 'NEW';

CREATE TABLE processed_events (                                  -- idempotent consumers (REQ-050)
    consumer      VARCHAR(40) NOT NULL,
    event_id      UUID        NOT NULL,
    processed_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (consumer, event_id)
);

CREATE TABLE notifications (                                     -- REQ-051
    id           UUID PRIMARY KEY,
    customer_id  UUID        NOT NULL REFERENCES customers (id),
    transfer_id  UUID        NOT NULL REFERENCES transfers (id),
    text         TEXT        NOT NULL,
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (customer_id, transfer_id)                            -- one notification per customer per transfer
);

-- append-only tables (INV-3, REQ-028)
CREATE FUNCTION forbid_change() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION '% is append-only: % is not allowed', TG_TABLE_NAME, TG_OP;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER ledger_entries_append_only
    BEFORE UPDATE OR DELETE ON ledger_entries
    FOR EACH ROW EXECUTE FUNCTION forbid_change();

CREATE TRIGGER journal_entries_append_only
    BEFORE UPDATE OR DELETE ON journal_entries
    FOR EACH ROW EXECUTE FUNCTION forbid_change();

CREATE TRIGGER transfer_events_append_only
    BEFORE UPDATE OR DELETE ON transfer_events
    FOR EACH ROW EXECUTE FUNCTION forbid_change();
