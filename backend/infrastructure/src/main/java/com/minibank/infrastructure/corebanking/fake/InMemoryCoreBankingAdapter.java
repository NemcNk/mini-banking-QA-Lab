package com.minibank.infrastructure.corebanking.fake;

import com.minibank.domain.corebanking.CoreBankingPort;
import com.minibank.domain.corebanking.PostingRequest;
import com.minibank.domain.corebanking.PostingResult;
import com.minibank.domain.money.Money;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A simple working core banking system in memory (a «fake»). It is the second implementation of the
 * port: it proves that the adapter can be replaced and it is used by fast tests.
 * It can be switched into the modes that real systems produce: no answer, rejection.
 */
public class InMemoryCoreBankingAdapter implements CoreBankingPort {

    /** Creates a fake in the SUCCESS mode with no postings. */
    public InMemoryCoreBankingAdapter() {
    }

    /** How the fake behaves when a posting arrives. */
    public enum Mode {
        /** The posting is accepted and a reference is returned. */
        SUCCESS,
        /** The posting is recorded but the answer is lost, so the caller gets UNKNOWN. */
        TIMEOUT,
        /** The posting is refused with a reason. */
        REJECT
    }

    /**
     * What the fake has recorded for one transfer.
     *
     * @param externalReference the reference returned for the posting
     * @param amount            the amount exactly as it was posted
     */
    public record RecordedPosting(String externalReference, Money amount) {}

    /** Recorded postings by transfer id. */
    private final Map<UUID, RecordedPosting> postings = new ConcurrentHashMap<>();
    /** The current behaviour of the fake. */
    private volatile Mode mode = Mode.SUCCESS;
    /** The reason returned in the REJECT mode. */
    private volatile String rejectReason = "REJECTED";

    /**
     * Posts a transfer according to the current mode.
     *
     * @param request the posting to make
     * @return accepted, rejected or unknown, depending on the mode
     */
    @Override
    public PostingResult post(PostingRequest request) {
        return switch (mode) {
            case REJECT -> new PostingResult.Rejected(rejectReason);
            case TIMEOUT -> {
                // The system took the posting but the answer was lost: the posting exists, the caller does not know.
                record(request);
                yield new PostingResult.Unknown("no answer");
            }
            case SUCCESS -> new PostingResult.Accepted(record(request).externalReference());
        };
    }

    /**
     * Records a posting; idempotent by transfer id, so the same transfer is recorded once.
     *
     * @param request the posting to record
     * @return the record of this transfer, new or already existing
     */
    private RecordedPosting record(PostingRequest request) {
        return postings.computeIfAbsent(request.transferId(),
                id -> new RecordedPosting("INMEM-" + id, request.amount()));
    }

    /**
     * Switches the behaviour of the fake.
     *
     * @param mode the new mode
     */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /**
     * Switches the fake to the REJECT mode with the given reason.
     *
     * @param reason the reason returned with every rejection
     */
    public void rejectWith(String reason) {
        this.rejectReason = reason;
        this.mode = Mode.REJECT;
    }

    /**
     * Looks up what was recorded for a transfer.
     *
     * @param transferId the transfer to look for
     * @return the record, or empty if nothing was recorded
     */
    public Optional<RecordedPosting> recorded(UUID transferId) {
        return Optional.ofNullable(postings.get(transferId));
    }

    /**
     * Counts the postings recorded for a transfer; the correct answer is 0 or 1.
     *
     * @param transferId the transfer to look for
     * @return the number of recorded postings of this transfer
     */
    public int recordedCount(UUID transferId) {
        return postings.containsKey(transferId) ? 1 : 0;
    }
}
