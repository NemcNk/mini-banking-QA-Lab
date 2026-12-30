package com.minibank.infrastructure.persistence;

import com.minibank.application.port.UnitOfWork;
import java.util.function.Supplier;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * A unit of work that runs the work in one database transaction. An exception thrown by the work rolls the
 * transaction back; a normal return commits it.
 */
public class TransactionalUnitOfWork implements UnitOfWork {

    /** Runs code in a transaction. */
    private final TransactionTemplate template;

    /**
     * Creates the unit of work.
     *
     * @param transactionManager the manager of the database transactions
     */
    public TransactionalUnitOfWork(PlatformTransactionManager transactionManager) {
        this.template = new TransactionTemplate(transactionManager);
    }

    /** {@inheritDoc} Runs the work in a transaction. */
    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return template.execute(status -> work.get());
    }
}
