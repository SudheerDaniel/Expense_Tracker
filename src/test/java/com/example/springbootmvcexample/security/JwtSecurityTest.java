package com.example.springbootmvcexample.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtSecurityTest {

    private JwtUtil jwtUtil;
    private JwtFilter jwtFilter;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "test-secret-that-is-at-least-32-bytes-ling!!");
        ReflectionTestUtils.setField(jwtUtil, "accessTokenExpiration", 900_000L);
        ReflectionTestUtils.setField(jwtUtil, "refreshTokenExpiration", 604_800_000L);
        jwtFilter = new JwtFilter(jwtUtil);
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void tokens_carryTheirType() {
        String access = jwtUtil.generateToken("a@b.com");
        String refresh = jwtUtil.generateRefreshToken("a@b.com");

        assertThat(jwtUtil.isAccessToken(access)).isTrue();
        assertThat(jwtUtil.isRefreshToken(access)).isFalse();
        assertThat(jwtUtil.isRefreshToken(refresh)).isTrue();
        assertThat(jwtUtil.isAccessToken(refresh)).isFalse();
        assertThat(jwtUtil.isAccessToken("garbage")).isFalse();
    }

    @Test
    void refreshToken_areUniqueEvenWhenIssuedInTheSameSecond() {
        String first = jwtUtil.generateRefreshToken("a@b.com");
        String second = jwtUtil.generateRefreshToken("a@b.com");

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void filter_accessToken_authenticate() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwtUtil.generateToken("a@b.com"));

        jwtFilter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).isEqualTo("a@b.com");
    }

    @Test
    void filter_refreshToken_doesNotAuthenticate() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwtUtil.generateRefreshToken("a@b.com"));

        jwtFilter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}