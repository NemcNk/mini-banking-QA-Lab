package com.minibank.api.config;

import com.minibank.application.account.AccountService;
import com.minibank.application.auth.AuthService;
import com.minibank.application.pin.PinService;
import com.minibank.application.port.AccountRepository;
import com.minibank.application.port.CustomerRepository;
import com.minibank.application.port.PinCredentialRepository;
import com.minibank.application.port.SecretHasher;
import com.minibank.application.port.TokenService;
import com.minibank.application.port.UnitOfWork;
import com.minibank.domain.auth.AuthPolicy;
import com.minibank.infrastructure.persistence.JdbcAccountRepository;
import com.minibank.infrastructure.persistence.JdbcCustomerRepository;
import com.minibank.infrastructure.persistence.JdbcPinCredentialRepository;
import com.minibank.infrastructure.persistence.TransactionalUnitOfWork;
import com.minibank.infrastructure.security.BCryptSecretHasher;
import com.minibank.infrastructure.security.JwtTokenService;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Assembles the application: connects the use cases of the application layer with the adapters of the
 * infrastructure layer. Only this module knows both sides (REQ-076), so the layers themselves do not need Spring
 * annotations.
 */
@Configuration
public class ApplicationConfig {

    /**
     * The source of the current time. Tests of the use cases replace it with a clock they can move.
     *
     * @return the system clock in UTC
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * The sign-in and PIN rules. The defaults are the parameters P-01, P-02 and P-03 of the SRS.
     *
     * @param loginMaxFailed    failed sign-in attempts that lock the account
     * @param loginLockMinutes  minutes the sign-in stays locked
     * @param pinMaxWrong       wrong PIN entries that lock the PIN
     * @param pinLockMinutes    minutes the PIN stays locked
     * @param tokenLifeMinutes  minutes an access token is valid
     * @return the policy
     */
    @Bean
    public AuthPolicy authPolicy(
            @Value("${minibank.auth.login-max-failed-attempts:5}") int loginMaxFailed,
            @Value("${minibank.auth.login-lock-minutes:30}") long loginLockMinutes,
            @Value("${minibank.auth.pin-max-wrong-entries:3}") int pinMaxWrong,
            @Value("${minibank.auth.pin-lock-minutes:15}") long pinLockMinutes,
            @Value("${minibank.auth.token-lifetime-minutes:15}") long tokenLifeMinutes) {
        return new AuthPolicy(loginMaxFailed, Duration.ofMinutes(loginLockMinutes), pinMaxWrong,
                Duration.ofMinutes(pinLockMinutes), Duration.ofMinutes(tokenLifeMinutes));
    }

    /**
     * Hashing of passwords and PINs.
     *
     * @param strength the BCrypt cost
     * @return the hasher
     */
    @Bean
    public SecretHasher secretHasher(@Value("${minibank.security.bcrypt-strength:10}") int strength) {
        return new BCryptSecretHasher(strength);
    }

    /**
     * Access tokens.
     *
     * @param secret the signing secret from the configuration
     * @param clock  the source of the current time
     * @param policy the rules, for the lifetime of a token
     * @return the token service
     */
    @Bean
    public TokenService tokenService(@Value("${minibank.security.jwt-secret}") String secret, Clock clock,
                                     AuthPolicy policy) {
        return new JwtTokenService(secret, clock, policy.tokenLifetime());
    }

    /**
     * The transaction boundary.
     *
     * @param transactionManager the manager of the database transactions
     * @return the unit of work
     */
    @Bean
    public UnitOfWork unitOfWork(PlatformTransactionManager transactionManager) {
        return new TransactionalUnitOfWork(transactionManager);
    }

    /**
     * Customers in the database.
     *
     * @param jdbc the database client
     * @return the repository
     */
    @Bean
    public CustomerRepository customerRepository(JdbcClient jdbc) {
        return new JdbcCustomerRepository(jdbc);
    }

    /**
     * PIN credentials in the database.
     *
     * @param jdbc the database client
     * @return the repository
     */
    @Bean
    public PinCredentialRepository pinCredentialRepository(JdbcClient jdbc) {
        return new JdbcPinCredentialRepository(jdbc);
    }

    /**
     * Accounts in the database.
     *
     * @param jdbc the database client
     * @return the repository
     */
    @Bean
    public AccountRepository accountRepository(JdbcClient jdbc) {
        return new JdbcAccountRepository(jdbc);
    }

    /**
     * The sign-in use case.
     *
     * @param customers  customers
     * @param pins       PIN credentials
     * @param hasher     hashing of passwords
     * @param tokens     access tokens
     * @param unitOfWork the transaction boundary
     * @param clock      the source of the current time
     * @param policy     the rules
     * @return the service
     */
    @Bean
    public AuthService authService(CustomerRepository customers, PinCredentialRepository pins, SecretHasher hasher,
                                   TokenService tokens, UnitOfWork unitOfWork, Clock clock, AuthPolicy policy) {
        return new AuthService(customers, pins, hasher, tokens, unitOfWork, clock, policy);
    }

    /**
     * The PIN use cases.
     *
     * @param customers  customers
     * @param pins       PIN credentials
     * @param hasher     hashing of PINs
     * @param unitOfWork the transaction boundary
     * @param clock      the source of the current time
     * @param policy     the rules
     * @return the service
     */
    @Bean
    public PinService pinService(CustomerRepository customers, PinCredentialRepository pins, SecretHasher hasher,
                                 UnitOfWork unitOfWork, Clock clock, AuthPolicy policy) {
        return new PinService(customers, pins, hasher, unitOfWork, clock, policy);
    }

    /**
     * The accounts use case.
     *
     * @param accounts accounts
     * @return the service
     */
    @Bean
    public AccountService accountService(AccountRepository accounts) {
        return new AccountService(accounts);
    }
}
