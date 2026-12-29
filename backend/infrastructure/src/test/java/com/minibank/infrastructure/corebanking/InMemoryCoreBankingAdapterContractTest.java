package com.minibank.infrastructure.corebanking;

import com.minibank.application.corebanking.CoreBankingPortContract;
import com.minibank.domain.corebanking.CoreBankingPort;
import com.minibank.domain.money.Money;
import com.minibank.infrastructure.corebanking.fake.InMemoryCoreBankingAdapter;
import com.minibank.infrastructure.corebanking.fake.InMemoryCoreBankingAdapter.Mode;
import java.util.UUID;

/**
 * Runs the port contract against the in-memory fake.
 * A Colvir adapter test (WireMock behind it) will extend the same contract in sprint 5.
 */
class InMemoryCoreBankingAdapterContractTest extends CoreBankingPortContract {

    private InMemoryCoreBankingAdapter adapter;

    /** {@inheritDoc} Creates the in-memory fake in the success mode. */
    @Override
    protected CoreBankingPort newAdapterInSuccessMode() {
        adapter = new InMemoryCoreBankingAdapter();
        return adapter;
    }

    /** {@inheritDoc} Switches the fake to the TIMEOUT mode. */
    @Override
    protected void simulateTimeout() {
        adapter.setMode(Mode.TIMEOUT);
    }

    /** {@inheritDoc} Switches the fake to the REJECT mode with the given reason. */
    @Override
    protected void simulateRejection(String reason) {
        adapter.rejectWith(reason);
    }

    /** {@inheritDoc} Switches the fake back to the SUCCESS mode. */
    @Override
    protected void simulateSuccess() {
        adapter.setMode(Mode.SUCCESS);
    }

    /** {@inheritDoc} Reads the number of postings recorded by the fake. */
    @Override
    protected int recordedPostings(UUID transferId) {
        return adapter.recordedCount(transferId);
    }

    /** {@inheritDoc} Reads the amount recorded by the fake. */
    @Override
    protected Money recordedAmount(UUID transferId) {
        return adapter.recorded(transferId).orElseThrow().amount();
    }
}
