package br.edu.ifce.eventif.config;

import br.edu.ifce.eventif.EventIfApplication;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class PostgresCredentialsValidatorTests {

    @Test
    void reportsBothMissingVariablesAtStartup() {
        SpringApplication application = new SpringApplication(EventIfApplication.class);
        application.setEnvironment(new MockEnvironment());

        assertThatIllegalStateException()
                .isThrownBy(application::run)
                .withMessageEndingWith("EVENTIF_DB_USER, EVENTIF_DB_PASSWORD");
    }

    @Test
    void reportsOnlyBlankPasswordAtStartup() {
        SpringApplication application = new SpringApplication(EventIfApplication.class);
        application.setEnvironment(new MockEnvironment()
                .withProperty("EVENTIF_DB_USER", "test-user")
                .withProperty("EVENTIF_DB_PASSWORD", "   "));

        assertThatIllegalStateException()
                .isThrownBy(application::run)
                .withMessageEndingWith(": EVENTIF_DB_PASSWORD");
    }
}
