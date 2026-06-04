package org.example.bai2;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class Main {
    public static void main(String[] args) throws Exception {

        // giả lập ENV (khi chạy thực tế phải set trong hệ điều hành)
        System.setProperty("JWT_SECRET_KEY",
                "THIS_IS_A_SUPER_SECURE_32+_BYTE_SECRET_KEY_123456");

        SecureTokenService service = new SecureTokenService();

        String userToken = service.generateAccessToken("user1");

        System.out.println("Valid token created");
        System.out.println("Validate now: " + service.validateToken(userToken));

        // -----------------------------
        // ATTACK SIMULATION
        // -----------------------------
        System.out.println("\n--- Attacker attempt ---");

        String fakeSecret = "WRONG_SECRET_KEY_1234567890123456";

        String forgedToken = Jwts.builder()
                .setSubject("admin")
                .setIssuedAt(new Date())
                .setExpiration(Date.from(
                        Instant.now().plus(15, ChronoUnit.MINUTES)
                ))
                .signWith(Keys.hmacShaKeyFor(fakeSecret.getBytes()),
                        SignatureAlgorithm.HS256)
                .compact();

        System.out.println("Forged token: " + forgedToken);

        System.out.println("Validation forged token: " +
                service.validateToken(forgedToken)); // ❌ phải FAIL

        // -----------------------------
        // TOKEN EXPIRY TEST
        // -----------------------------
        System.out.println("\n--- Expiry test ---");

        System.out.println("Wait 2 seconds...");
        Thread.sleep(2000);

        System.out.println("Still valid: " +
                service.validateToken(userToken));

        System.out.println("\nToken will expire after 15 minutes (configured via ChronoUnit.MINUTES)");
    }
}
