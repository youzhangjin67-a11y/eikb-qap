package com.eikb.qap.security;

import com.eikb.qap.config.AppProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {
    @Test
    void generateAndParseToken() {
        AppProperties properties = new AppProperties();
        properties.getJwt().setSecret("test-secret-must-be-at-least-32-characters");
        properties.getJwt().setTtlMinutes(60);
        JwtService jwtService = new JwtService(properties);

        String token = jwtService.generate(7L, "alice");
        AuthUser user = jwtService.parse(token);

        assertThat(user.id()).isEqualTo(7L);
        assertThat(user.username()).isEqualTo("alice");
    }
}
