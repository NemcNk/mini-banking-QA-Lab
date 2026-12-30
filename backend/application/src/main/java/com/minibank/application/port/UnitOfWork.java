package com.minibank.application.port;

import java.util.function.Supplier;

/**
 * A boundary of a database transaction. Everything done inside {@link #inTransaction(Supplier)} is committed
 * together or not at all. Locks taken by the repositories last until the end of the unit.
 * Note: an exception thrown inside the unit cancels it, so a use case that must save a change and then report an
 * error returns its outcome from the unit and throws after it.
 */
public interface UnitOfWork {

    /**
     * Runs the work in one transaction.
     *
     * @param work the work to do
     * @param <T>  the type of the result
     * @return what the work returned
     */
    <T> T inTransaction(Supplier<T> work);
}
