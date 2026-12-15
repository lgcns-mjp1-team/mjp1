package com.mjp1team.mjp1.security;

import com.mjp1team.mjp1.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {
    private final SecretKey key;
    private final long accessExpiration;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.access-expiration}") long accessExpiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessExpiration = accessExpiration;
    }

    public String createAccessToken(Long memberId, Role role) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(memberId))   // sub: 누구의 토큰인지
                .claim("role", role.name())          // 커스텀 클레임
                .issuedAt(now)                       // iat
                .expiration(new Date(now.getTime() + accessExpiration))  // exp
                .signWith(key)                       // HS256 (키 길이로 자동 선택)
                .compact();
    }

    /** 서명·만료 검증 후 payload 반환. 실패 시 JwtException 발생 */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
