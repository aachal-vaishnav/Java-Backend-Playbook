
package springsecurity.SpringSecurity.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JWTService {

    @Value("${jwt.secret}")
    private String secretKey;

    // Generate JWT Token
    public String generateToken(String name) {

        Map<String, Object> claims = new HashMap<>();

        long currentTime = System.currentTimeMillis();

        return Jwts.builder()
                .claims(claims)
                .subject(name)
                .issuedAt(new Date(currentTime))
                .expiration(new Date(currentTime + 10 * 60 * 1000))
                .signWith(getKey())
                .compact();
    }

    // Generate Secret Key
    private SecretKey getKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Extract Username
    public String extractName(String token) {

        return extractClaims(token, Claims::getSubject);
    }

    // Extract Particular Claim
    public <T> T extractClaims(
            String token,
            Function<Claims, T> claimResolver) {

        final Claims claims = extractAllClaims(token);

        return claimResolver.apply(claims);
    }

    // Extract All Claims
    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Validate JWT Token
    public boolean validateToken(
            String token,
            UserDetails userDetails) {

        final String username = extractName(token);

        return username.equals(userDetails.getUsername())
                && extractClaims(token, Claims::getExpiration)
                .after(new Date());
    }
}
