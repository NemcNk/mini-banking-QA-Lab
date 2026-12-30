package com.minibank.application.support;

import com.minibank.application.port.UnitOfWork;
import java.util.function.Supplier;

/**
 * A unit of work for tests that has no database: it just runs the work.
 */
public class DirectUnitOfWork implements UnitOfWork {

    /** {@inheritDoc} Runs the work at once. */
    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return work.get();
    }
}
