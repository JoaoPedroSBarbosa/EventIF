package br.edu.eventif.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmailNormalizerTest {

    @Test
    void removesOuterWhitespaceAndLowercasesEmail() {
        assertThat(EmailNormalizer.normalize("  ADMIN@EventIF.Local  ")).isEqualTo("admin@eventif.local");
    }
}
