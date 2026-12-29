package com.minibank.application.corebanking;

import static org.assertj.core.api.Assertions.assertThat;

import com.minibank.domain.corebanking.CoreBankingPort;
import com.minibank.domain.corebanking.PostingRequest;
import com.minibank.domain.corebanking.PostingResult;
import com.minibank.domain.money.Money;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Contract of the core banking port (REQ-052, ADR: the domain does not know the core banking product).
 *
 * One set of checks, written in the language of the domain, that EVERY adapter must pass:
 * the in-memory fake, the Colvir adapter and any future adapter (for example Thought Machine Vault).
 * An adapter test extends this class and tells it how to produce the situations
 * (timeout, rejection) and how to look at what the core banking system recorded.
 */
public abstract class CoreBankingPortContract {

    /**
     * Creates the adapter under test.
     *
     * @return a fresh adapter in the mode «everything works»
     */
    protected abstract CoreBankingPort newAdapterInSuccessMode();

    /** Makes the core banking system accept postings but give no answer from now on. */
    protected abstract void simulateTimeout();

    /**
     * Makes the core banking system reject postings from now on.
     *
     * @param reason the reason the rejection must carry
     */
    protected abstract void simulateRejection(String reason);

    /** Makes the core banking system work normally again. */
    protected abstract void simulateSuccess();

    /**
     * Counts the postings the core banking system has recorded for a transfer.
     *
     * @param transferId the transfer to look for
     * @return the number of recorded postings
     */
    protected abstract int recordedPostings(UUID transferId);

    /**
     * Reads the amount the core banking system recorded for a transfer.
     *
     * @param transferId the transfer to look for
     * @return the recorded amount
     */
    protected abstract Money recordedAmount(UUID transferId);

    private CoreBankingPort port;

    /** Creates a fresh adapter before every test. */
    @BeforeEach
    void createAdapter() {
        port = newAdapterInSuccessMode();
    }

    /**
     * Builds a posting request between two fixed accounts.
     *
     * @param transferId the transfer to post
     * @param minorUnits the amount in tiyn
     * @return the request
     */
    private PostingRequest request(UUID transferId, long minorUnits) {
        return new PostingRequest(transferId, "ACC-A", "ACC-B", Money.of(minorUnits, "KZT"));
    }

    /** A normal posting is accepted and has a reference. */
    @Test
    void acceptsAPosting() {
        PostingResult result = port.post(request(UUID.randomUUID(), 1000));

        assertThat(result).isInstanceOfSatisfying(PostingResult.Accepted.class,
                accepted -> assertThat(accepted.externalReference()).isNotBlank());
    }

    /** The same transfer posted twice gives the same answer and one posting. */
    @Test
    void samePostingTwiceIsRecognisedAsOne() {
        UUID transferId = UUID.randomUUID();

        PostingResult first = port.post(request(transferId, 1000));
        PostingResult second = port.post(request(transferId, 1000));

        assertThat(first).isInstanceOf(PostingResult.Accepted.class);
        assertThat(second).isEqualTo(first);
        assertThat(recordedPostings(transferId)).isEqualTo(1);
    }

    /** No answer is UNKNOWN and never a rejection. */
    @Test
    void noAnswerIsUnknownAndNotARejection() {
        simulateTimeout();

        PostingResult result = port.post(request(UUID.randomUUID(), 1000));

        assertThat(result).isInstanceOf(PostingResult.Unknown.class);
    }

    /** A retry after no answer is accepted and does not create a second posting. */
    @Test
    void retryAfterNoAnswerDoesNotPostTwice() {
        UUID transferId = UUID.randomUUID();
        simulateTimeout();
        port.post(request(transferId, 1000));

        simulateSuccess();
        PostingResult retry = port.post(request(transferId, 1000));

        assertThat(retry).isInstanceOf(PostingResult.Accepted.class);
        assertThat(recordedPostings(transferId)).isEqualTo(1);
    }

    /** A rejection carries its reason. */
    @Test
    void rejectionCarriesAReason() {
        simulateRejection("ACCOUNT_CLOSED");

        PostingResult result = port.post(request(UUID.randomUUID(), 1000));

        assertThat(result).isInstanceOfSatisfying(PostingResult.Rejected.class,
                rejected -> assertThat(rejected.reason()).isEqualTo("ACCOUNT_CLOSED"));
    }

    /** The amount reaches the core banking system unchanged. */
    @Test
    void amountIsPassedWithoutRounding() {
        UUID transferId = UUID.randomUUID();

        port.post(request(transferId, 123_456_789L));

        assertThat(recordedAmount(transferId)).isEqualTo(Money.of(123_456_789L, "KZT"));
    }
}
