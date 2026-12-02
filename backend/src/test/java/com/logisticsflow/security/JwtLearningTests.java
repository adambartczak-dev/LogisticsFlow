package com.logisticsflow.security;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import java.time.Instant;

import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtLearningTests {

    private static final String ISSUER =
            "https://issuer.example.invalid/logisticsflow";

    private static final String AUDIENCE =
            "logisticsflow-api";

    private static KeyPair keyPair;

    private static NimbusJwtDecoder jwtDecoder;

    @BeforeAll
    static void setUp() throws Exception {

        keyPair = generateKeyPair();

        jwtDecoder = NimbusJwtDecoder
                .withPublicKey(
                        (RSAPublicKey) keyPair.getPublic()
                )
                .signatureAlgorithm(SignatureAlgorithm.RS256)
                .build();

        OAuth2TokenValidator<Jwt> issuerAndTimeValidator =
                JwtValidators.createDefaultWithIssuer(
                        ISSUER
                );

        OAuth2TokenValidator<Jwt> audienceValidator =
                jwt -> {

                    if (jwt.getAudience() != null
                            && jwt.getAudience().contains(AUDIENCE)) {

                        return OAuth2TokenValidatorResult.success();
                    }

                    return validationFailure(
                            "Invalid token audience."
                    );
                };

        OAuth2TokenValidator<Jwt> expirationValidator =
                jwt -> {

                    if (jwt.getExpiresAt() != null) {

                        return OAuth2TokenValidatorResult.success();
                    }

                    return validationFailure(
                            "Expiration claim is required."
                    );
                };

        OAuth2TokenValidator<Jwt> tokenUseValidator =
                jwt -> {

                    if ("access".equals(
                            jwt.getClaimAsString("token_use")
                    )) {

                        return OAuth2TokenValidatorResult.success();
                    }

                    return validationFailure(
                            "Invalid token purpose."
                    );
                };

        jwtDecoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerAndTimeValidator,
                        audienceValidator,
                        expirationValidator,
                        tokenUseValidator
                )
        );
    }

    @Test
    void validTokenShouldBeAccepted()
            throws Exception {

        String token = createToken(
                keyPair,
                ISSUER,
                AUDIENCE,
                Instant.now().plusSeconds(300),
                null,
                "access"
        );

        String[] parts = token.split("\\.");

        assertEquals(3, parts.length);

        String header = decodeBase64Url(parts[0]);
        String payload = decodeBase64Url(parts[1]);

        System.out.println("=== JWT HEADER ===");
        System.out.println(header);

        System.out.println("=== JWT PAYLOAD ===");
        System.out.println(payload);

        Jwt jwt = jwtDecoder.decode(token);

        assertEquals("user-123", jwt.getSubject());

        assertEquals(
                "reader",
                jwt.getClaimAsString("preferred_username")
        );

        assertEquals(
                "READER",
                jwt.getClaimAsString("role")
        );

        assertTrue(
                jwt.getAudience().contains(AUDIENCE)
        );

        assertNotNull(jwt.getExpiresAt());

        System.out.println("JWT signature is valid.");
        System.out.println("JWT claims are valid.");
    }

    @Test
    void modifiedPayloadShouldBeRejected()
            throws Exception {

        String token = createValidToken();

        String[] parts = token.split("\\.");

        String originalPayload =
                decodeBase64Url(parts[1]);

        assertTrue(originalPayload.contains("READER"));

        String modifiedPayload =
                originalPayload.replace("READER", "ADMIN");

        String encodedPayload = Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        modifiedPayload.getBytes(
                                StandardCharsets.UTF_8
                        )
                );

        String modifiedToken =
                parts[0]
                        + "."
                        + encodedPayload
                        + "."
                        + parts[2];

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(modifiedToken)
        );
    }

    @Test
    void expiredTokenShouldBeRejected()
            throws Exception {

        String token = createToken(
                keyPair,
                ISSUER,
                AUDIENCE,
                Instant.now().minusSeconds(300),
                null,
                "access"
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void tokenWithoutExpirationShouldBeRejected()
            throws Exception {

        String token = createToken(
                keyPair,
                ISSUER,
                AUDIENCE,
                null,
                null,
                "access"
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void tokenWithFutureNotBeforeShouldBeRejected()
            throws Exception {

        String token = createToken(
                keyPair,
                ISSUER,
                AUDIENCE,
                Instant.now().plusSeconds(900),
                Instant.now().plusSeconds(300),
                "access"
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void tokenWithWrongIssuerShouldBeRejected()
            throws Exception {

        String token = createToken(
                keyPair,
                "https://other-issuer.example.invalid",
                AUDIENCE,
                Instant.now().plusSeconds(300),
                null,
                "access"
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void tokenWithWrongAudienceShouldBeRejected()
            throws Exception {

        String token = createToken(
                keyPair,
                ISSUER,
                "another-api",
                Instant.now().plusSeconds(300),
                null,
                "access"
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void tokenSignedWithAnotherKeyShouldBeRejected()
            throws Exception {

        KeyPair anotherKeyPair = generateKeyPair();

        String token = createToken(
                anotherKeyPair,
                ISSUER,
                AUDIENCE,
                Instant.now().plusSeconds(300),
                null,
                "access"
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    @Test
    void tokenWithWrongPurposeShouldBeRejected()
            throws Exception {

        String token = createToken(
                keyPair,
                ISSUER,
                AUDIENCE,
                Instant.now().plusSeconds(300),
                null,
                "refresh"
        );

        assertThrows(
                JwtException.class,
                () -> jwtDecoder.decode(token)
        );
    }

    private static String createValidToken()
            throws Exception {

        return createToken(
                keyPair,
                ISSUER,
                AUDIENCE,
                Instant.now().plusSeconds(300),
                null,
                "access"
        );
    }

    private static String createToken(
            KeyPair signingKeyPair,
            String issuer,
            String audience,
            Instant expiresAt,
            Instant notBefore,
            String tokenUse
    ) throws Exception {

        Instant now = Instant.now();

        Instant issuedAt = now.minusSeconds(600);

        JWTClaimsSet.Builder claimsBuilder =
                new JWTClaimsSet.Builder()
                        .issuer(issuer)
                        .subject("user-123")
                        .audience(List.of(audience))
                        .issueTime(Date.from(issuedAt))
                        .jwtID(UUID.randomUUID().toString())
                        .claim("preferred_username", "reader")
                        .claim("role", "READER")
                        .claim("scope", "inventory.read")
                        .claim("token_use", tokenUse);

        if (expiresAt != null) {

            claimsBuilder.expirationTime(
                    Date.from(expiresAt)
            );
        }

        if (notBefore != null) {

            claimsBuilder.notBeforeTime(
                    Date.from(notBefore)
            );
        }

        JWSHeader header =
                new JWSHeader.Builder(JWSAlgorithm.RS256)
                        .type(JOSEObjectType.JWT)
                        .keyID("learning-key")
                        .build();

        SignedJWT signedJWT = new SignedJWT(
                header,
                claimsBuilder.build()
        );

        signedJWT.sign(
                new RSASSASigner(
                        (RSAPrivateKey)
                                signingKeyPair.getPrivate()
                )
        );

        return signedJWT.serialize();
    }

    private static KeyPair generateKeyPair()
            throws Exception {

        KeyPairGenerator generator =
                KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        return generator.generateKeyPair();
    }

    private static String decodeBase64Url(
            String value
    ) {

        byte[] decoded = Base64
                .getUrlDecoder()
                .decode(value);

        return new String(
                decoded,
                StandardCharsets.UTF_8
        );
    }

    private static OAuth2TokenValidatorResult validationFailure(
            String message
    ) {

        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(
                        "invalid_token",
                        message,
                        null
                )
        );
    }
}