package com.minibank.domain.corebanking;

/**
 * The domain's view of the core banking system (REQ-052). It speaks the language of the domain:
 * nothing here depends on Colvir or on any other core banking product. Adapters translate.
 */
public interface CoreBankingPort {

    /**
     * Posts a completed transfer to the core banking system. Posting the same transfer again
     * must be recognised as the same posting (idempotency by transfer id).
     *
     * @param request the posting to make
     * @return the outcome: accepted, rejected or unknown
     */
    PostingResult post(PostingRequest request);
}
