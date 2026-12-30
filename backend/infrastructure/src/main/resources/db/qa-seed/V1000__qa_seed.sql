-- QA SEED: fixed customers for the automated tests of the profile qa. It is loaded only when the profile qa is active
-- (see application-qa.yml) and is meant to be replaced by the Test Control API (/test/seed, REQ-066) in sprint 3.
-- Every customer has the password Passw0rd! . Phone numbers are +770100000NN. The PIN, where set, is 1234.
-- The tests that change the state of a customer (lock, PIN creation) need a fresh database: run make down, make up.
-- Opening balances are journal entries of the kind OPENING_BALANCE from SYSTEM_FUNDING_KZT, never transfers (ADR-002).

INSERT INTO accounts (id, customer_id, account_number, account_type, currency, balance_minor)
VALUES ('a0000000-0000-0000-0000-00000000ff01', NULL, 'SYSTEM_FUNDING_KZT', 'SYSTEM', 'KZT', -1544500);

-- Nursultan: sign-in and accounts (read only)
INSERT INTO customers (id, phone, password_hash) VALUES ('c0000000-0000-0000-0000-000000000001', '+77010000001', '$2b$10$7rTOSE5S8d4NTHgj/5E1PuPfSCD05RHFSUfY65aIhTf3kuajSDzQC');
INSERT INTO accounts (id, customer_id, account_number, account_type, currency, balance_minor)
VALUES ('a0000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', '4000000000000001', 'CUSTOMER', 'KZT', 1000000);
INSERT INTO journal_entries (id, kind) VALUES ('b0000000-0000-0000-0000-000000000001', 'OPENING_BALANCE');
INSERT INTO ledger_entries (journal_id, account_id, entry_type, amount, currency) VALUES
 ('b0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-00000000ff01', 'DEBIT', 1000000, 'KZT'),
 ('b0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'CREDIT', 1000000, 'KZT');

-- Aigerim: PIN 1234 is set (read only)
INSERT INTO customers (id, phone, password_hash) VALUES ('c0000000-0000-0000-0000-000000000002', '+77010000002', '$2b$10$iIA2BqmXi.OO3Y6aUTvVJORVxe02OwDLXEpyzswS2uDzS/NUC5QUy');
INSERT INTO pin_credentials (customer_id, pin_hash) VALUES ('c0000000-0000-0000-0000-000000000002', '$2b$10$CuBiIvphKmLrp7PXdnFBG.SvhgG0u/sbdUA73q7TXE.GyHBnsOYRK');
INSERT INTO accounts (id, customer_id, account_number, account_type, currency, balance_minor)
VALUES ('a0000000-0000-0000-0000-000000000002', 'c0000000-0000-0000-0000-000000000002', '4000000000000002', 'CUSTOMER', 'KZT', 500000);
INSERT INTO journal_entries (id, kind) VALUES ('b0000000-0000-0000-0000-000000000002', 'OPENING_BALANCE');
INSERT INTO ledger_entries (journal_id, account_id, entry_type, amount, currency) VALUES
 ('b0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-00000000ff01', 'DEBIT', 500000, 'KZT'),
 ('b0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000002', 'CREDIT', 500000, 'KZT');

-- Madina: sign-in lock test
INSERT INTO customers (id, phone, password_hash) VALUES ('c0000000-0000-0000-0000-000000000003', '+77010000003', '$2b$10$LRT2IHVu2xaJR9OzoDu3AubsGSpPDHRXqLzhL5Mjpb9G2eEzHJZ2.');
INSERT INTO accounts (id, customer_id, account_number, account_type, currency, balance_minor)
VALUES ('a0000000-0000-0000-0000-000000000003', 'c0000000-0000-0000-0000-000000000003', '4000000000000003', 'CUSTOMER', 'KZT', 10000);
INSERT INTO journal_entries (id, kind) VALUES ('b0000000-0000-0000-0000-000000000003', 'OPENING_BALANCE');
INSERT INTO ledger_entries (journal_id, account_id, entry_type, amount, currency) VALUES
 ('b0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-00000000ff01', 'DEBIT', 10000, 'KZT'),
 ('b0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000003', 'CREDIT', 10000, 'KZT');

-- Uliana: PIN lock test
INSERT INTO customers (id, phone, password_hash) VALUES ('c0000000-0000-0000-0000-000000000004', '+77010000004', '$2b$10$9y4Sp6MHILOmFNNwOWfWbeqXuoQRe.8.sCw9FVto09SrfbHseLV12');
INSERT INTO pin_credentials (customer_id, pin_hash) VALUES ('c0000000-0000-0000-0000-000000000004', '$2b$10$21bnktCZsM3hojxCAd2DvuJhXjx30kb00k7F/Y3Y0I8j4dqu0xCHG');
INSERT INTO accounts (id, customer_id, account_number, account_type, currency, balance_minor)
VALUES ('a0000000-0000-0000-0000-000000000004', 'c0000000-0000-0000-0000-000000000004', '4000000000000004', 'CUSTOMER', 'KZT', 20000);
INSERT INTO journal_entries (id, kind) VALUES ('b0000000-0000-0000-0000-000000000004', 'OPENING_BALANCE');
INSERT INTO ledger_entries (journal_id, account_id, entry_type, amount, currency) VALUES
 ('b0000000-0000-0000-0000-000000000004', 'a0000000-0000-0000-0000-00000000ff01', 'DEBIT', 20000, 'KZT'),
 ('b0000000-0000-0000-0000-000000000004', 'a0000000-0000-0000-0000-000000000004', 'CREDIT', 20000, 'KZT');

-- Arman: concurrent wrong PIN test
INSERT INTO customers (id, phone, password_hash) VALUES ('c0000000-0000-0000-0000-000000000005', '+77010000005', '$2b$10$O9HW.49.lWdexJgLQw5JA.W4EoDt/mRgjOmazLKHoHcmMnGbmGgkC');
INSERT INTO pin_credentials (customer_id, pin_hash) VALUES ('c0000000-0000-0000-0000-000000000005', '$2b$10$WThicmXIkm5a7PBeW7vSX.U/An4wODXsdPcklSNd3ygQk7CfbnG6u');
INSERT INTO accounts (id, customer_id, account_number, account_type, currency, balance_minor)
VALUES ('a0000000-0000-0000-0000-000000000005', 'c0000000-0000-0000-0000-000000000005', '4000000000000005', 'CUSTOMER', 'KZT', 10000);
INSERT INTO journal_entries (id, kind) VALUES ('b0000000-0000-0000-0000-000000000005', 'OPENING_BALANCE');
INSERT INTO ledger_entries (journal_id, account_id, entry_type, amount, currency) VALUES
 ('b0000000-0000-0000-0000-000000000005', 'a0000000-0000-0000-0000-00000000ff01', 'DEBIT', 10000, 'KZT'),
 ('b0000000-0000-0000-0000-000000000005', 'a0000000-0000-0000-0000-000000000005', 'CREDIT', 10000, 'KZT');

-- Yulia: no accounts (read only)
INSERT INTO customers (id, phone, password_hash) VALUES ('c0000000-0000-0000-0000-000000000006', '+77010000006', '$2b$10$0Z43VBq1C.nsKk2k847l2.kgct/Mrk57MN3SIId2pwh/QC.oUL/yG');

-- Asel: PIN creation test
INSERT INTO customers (id, phone, password_hash) VALUES ('c0000000-0000-0000-0000-000000000007', '+77010000007', '$2b$10$/EPBqZDnhpbbCWQf8.K.PO88tf/3ymtAIZAo5sNFPerq6sdX/MCJu');
INSERT INTO accounts (id, customer_id, account_number, account_type, currency, balance_minor)
VALUES ('a0000000-0000-0000-0000-000000000007', 'c0000000-0000-0000-0000-000000000007', '4000000000000007', 'CUSTOMER', 'KZT', 4500);
INSERT INTO journal_entries (id, kind) VALUES ('b0000000-0000-0000-0000-000000000007', 'OPENING_BALANCE');
INSERT INTO ledger_entries (journal_id, account_id, entry_type, amount, currency) VALUES
 ('b0000000-0000-0000-0000-000000000007', 'a0000000-0000-0000-0000-00000000ff01', 'DEBIT', 4500, 'KZT'),
 ('b0000000-0000-0000-0000-000000000007', 'a0000000-0000-0000-0000-000000000007', 'CREDIT', 4500, 'KZT');
