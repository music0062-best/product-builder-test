package com.vera.styling.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AccountServiceTest {

    @Test
    void masksAllButTheStartOfTheLocalPart() {
        assertThat(AccountService.maskEmail("demo@example.com")).isEqualTo("de**@example.com");
        assertThat(AccountService.maskEmail("abcdefgh@mail.co.kr")).isEqualTo("ab******@mail.co.kr");
        assertThat(AccountService.maskEmail("ab@x.io")).isEqualTo("a**@x.io");
        assertThat(AccountService.maskEmail("a@x.io")).isEqualTo("a**@x.io");
    }
}
