package com.elleined.philippine_location_api.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

@TestConfiguration
public class NoOpTransactionManagerConfig {

    @Bean
    public PlatformTransactionManager transactionManager() {
        return new AbstractPlatformTransactionManager() {
            @Override
            protected Object doGetTransaction() {
                return new Object();
            }

            @Override
            protected void doBegin(Object transaction, TransactionDefinition definition) {
                // no-op for web slice integration tests
            }

            @Override
            protected void doCommit(DefaultTransactionStatus status) {
                // no-op for web slice integration tests
            }

            @Override
            protected void doRollback(DefaultTransactionStatus status) {
                // no-op for web slice integration tests
            }
        };
    }
}
