package com.ebusiness.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.Nullable;

import java.util.Date;
import java.util.Map;

/**
 * @author suyh
 * @since 2024-08-28
 */
@Slf4j
public final class TokenUtils {
    private static final String secret = "92pL3aG8sR5dF1vB4nM6kJ0wE2tY7hU9";

    public static final String USER_ID_KEY = "userId";

    public static String createToken(Map<String, Object> claims, Integer tokenId, String username, Integer tokenSeconds) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + tokenSeconds * 1000L);

        log.debug("create token, userId: {}, tokenId: {}", claims.get(USER_ID_KEY), tokenId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setId(tokenId + "")
                .setIssuedAt(now)
                .setExpiration(expireDate)
                .signWith(SignatureAlgorithm.HS512, secret).compact();
    }

    @Nullable
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception exception) {
            log.error("token parse failed. token: {}, message: {}", token, exception.getMessage());
            return null;
        }
    }
}
