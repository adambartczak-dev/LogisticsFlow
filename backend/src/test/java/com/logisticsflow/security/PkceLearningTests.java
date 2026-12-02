package com.logisticsflow.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class PkceLearningTests {

    @Test
    void codeChallengeShouldMatchStandardExample()
            throws Exception {

        String codeVerifier =
                "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";

        String expectedCodeChallenge =
                "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM";

        String actualCodeChallenge =
                createCodeChallenge(codeVerifier);

        assertEquals(
                expectedCodeChallenge,
                actualCodeChallenge
        );

        System.out.println("Code Verifier:");
        System.out.println(codeVerifier);

        System.out.println("Code Challenge:");
        System.out.println(actualCodeChallenge);
    }

    @Test
    void generatedVerifierShouldBeValid()
            throws Exception {

        String codeVerifier = generateCodeVerifier();

        String codeChallenge =
                createCodeChallenge(codeVerifier);

        assertEquals(43, codeVerifier.length());
        assertEquals(43, codeChallenge.length());

        assertTrue(
                codeVerifier.matches("[A-Za-z0-9_-]+")
        );
    }

    @Test
    void differentVerifierShouldProduceDifferentChallenge()
            throws Exception {

        String codeVerifier =
                "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";

        String modifiedVerifier =
                "a" + codeVerifier.substring(1);

        String originalChallenge =
                createCodeChallenge(codeVerifier);

        String modifiedChallenge =
                createCodeChallenge(modifiedVerifier);

        assertNotEquals(
                originalChallenge,
                modifiedChallenge
        );
    }

    private static String generateCodeVerifier() {

        SecureRandom secureRandom = new SecureRandom();

        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        return Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private static String createCodeChallenge(
            String codeVerifier
    ) throws Exception {

        MessageDigest messageDigest =
                MessageDigest.getInstance("SHA-256");

        byte[] hash = messageDigest.digest(
                codeVerifier.getBytes(
                        StandardCharsets.US_ASCII
                )
        );

        return Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(hash);
    }
}