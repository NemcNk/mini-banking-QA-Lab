package com.minibank.domain.corebanking;

/**
 * The result of a posting. There are three outcomes, and UNKNOWN is not a failure (REQ-054):
 * when there is no answer, the posting may or may not have happened, so it must be retried
 * and recognised by the transfer id.
 */
public sealed interface PostingResult
        permits PostingResult.Accepted, PostingResult.Rejected, PostingResult.Unknown {

    /**
     * The core banking system accepted the posting.
     *
     * @param externalReference the reference given by the core banking system
     */
    record Accepted(String externalReference) implements PostingResult {}

    /**
     * The core banking system refused the posting.
     *
     * @param reason why the posting was refused
     */
    record Rejected(String reason) implements PostingResult {}

    /**
     * There was no answer, so the posting may or may not have happened.
     *
     * @param detail what is known about the failure, for the log
     */
    record Unknown(String detail) implements PostingResult {}
}
