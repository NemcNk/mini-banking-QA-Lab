package com.minibank.qa.api.support;

/**
 * The fixed customers of the QA environment (migration {@code db/qa-seed/V1000__qa_seed.sql}). Every customer has
 * the same password; the PIN, where set, is {@link #PIN}. The customers are split by purpose, because tests that
 * lock a customer or create a PIN change the state, which stays until the database is created again.
 * They will be replaced by customers created through the Test Control API (sprint 3).
 */
public final class Users {

    /** The password of every seeded customer. */
    public static final String PASSWORD = "Passw0rd!";

    /** The PIN of the seeded customers that have one. */
    public static final String PIN = "1234";

    /** Read only: signs in, has one account with 1 000 000 tiyn and no PIN. */
    public static final String NURSULTAN = "+77010000001";

    /** Read only: has a PIN and one account with 500 000 tiyn. */
    public static final String AIGERIM = "+77010000002";

    /** Changes state: the sign-in lock test. */
    public static final String MADINA = "+77010000003";

    /** Changes state: the PIN lock test. */
    public static final String ULIANA = "+77010000004";

    /** Changes state: the concurrent wrong PIN test. */
    public static final String ARMAN = "+77010000005";

    /** Read only: has no accounts and no PIN. */
    public static final String YULIA = "+77010000006";

    /** Changes state: the PIN creation test. */
    public static final String ASEL = "+77010000007";

    /** Prevents instantiation of this constants class. */
    private Users() {
    }
}
