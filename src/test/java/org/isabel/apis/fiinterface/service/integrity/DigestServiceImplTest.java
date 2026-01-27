package org.isabel.apis.fiinterface.service.integrity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DigestServiceImpl Tests")
class DigestServiceImplTest {

    private DigestServiceImpl digestService;

    @BeforeEach
    void setUp() {
        digestService = new DigestServiceImpl();
    }

    // Helper method to calculate expected digest for verification
    private String calculateExpectedDigest(String payload) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            md.update(payload.getBytes(StandardCharsets.UTF_8));
            String digest = Base64
                    .getEncoder()
                    .encodeToString(md.digest());
            return "SHA-512=" + digest;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-512 algorithm not available", e);
        }
    }

    @Nested
    @DisplayName("Digest Creation Tests")
    class DigestCreationTests {

        @Test
        @DisplayName("Should create digest for simple string")
        void shouldCreateDigestForSimpleString() {
            String payload = "test";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            // Verify the digest is correctly formatted
            String digestPart = result.substring("SHA-512=".length());
            assertDoesNotThrow(() -> Base64
                    .getDecoder()
                    .decode(digestPart));
        }

        @Test
        @DisplayName("Should create digest for empty string")
        void shouldCreateDigestForEmptyString() {
            String payload = "";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            // Empty string should produce a specific SHA-512 hash
            String expected = calculateExpectedDigest("");
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should create digest for JSON payload")
        void shouldCreateDigestForJsonPayload() {
            String payload = "{\"name\":\"test\",\"value\":123,\"nested\":{\"field\":\"data\"}}";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should create digest for XML payload")
        void shouldCreateDigestForXmlPayload() {
            String payload = "<?xml version=\"1.0\"?><root><element>value</element></root>";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should create digest for URL encoded payload")
        void shouldCreateDigestForUrlEncodedPayload() {
            String payload = "param1=value1&param2=value%20with%20spaces&param3=123";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should create consistent digest for same input")
        void shouldCreateConsistentDigestForSameInput() {
            String payload = "consistent test data";

            String result1 = digestService.createDigest(payload);
            String result2 = digestService.createDigest(payload);

            assertEquals(result1, result2);
        }

        @Test
        @DisplayName("Should create different digests for different inputs")
        void shouldCreateDifferentDigestsForDifferentInputs() {
            String payload1 = "test data 1";
            String payload2 = "test data 2";

            String result1 = digestService.createDigest(payload1);
            String result2 = digestService.createDigest(payload2);

            assertNotEquals(result1, result2);
        }

        @Test
        @DisplayName("Should be case sensitive")
        void shouldBeCaseSensitive() {
            String payload1 = "Test";
            String payload2 = "test";

            String result1 = digestService.createDigest(payload1);
            String result2 = digestService.createDigest(payload2);

            assertNotEquals(result1, result2);
        }
    }

    @Nested
    @DisplayName("Special Characters Tests")
    class SpecialCharactersTests {

        @Test
        @DisplayName("Should handle Unicode characters")
        void shouldHandleUnicodeCharacters() {
            String payload = "Hello 世界 🌍 émoji";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should handle special symbols")
        void shouldHandleSpecialSymbols() {
            String payload = "!@#$%^&*()_+-=[]{}|;':\",./<>?`~";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should handle newlines and whitespace")
        void shouldHandleNewlinesAndWhitespace() {
            String payload = "line1\nline2\r\nline3\ttab\r  spaces  ";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should handle very long strings")
        void shouldHandleVeryLongStrings() {
            String payload = "a".repeat(10000);
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should handle binary-like data")
        void shouldHandleBinaryLikeData() {
            String payload = "\u0000\u0001\u0002\u0003\u00FF";
            String result = digestService.createDigest(payload);

            assertNotNull(result);
            assertTrue(result.startsWith("SHA-512="));

            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }
    }

    @Nested
    @DisplayName("Algorithm Verification Tests")
    class AlgorithmVerificationTests {

        @Test
        @DisplayName("Should use SHA-512 algorithm")
        void shouldUseSha512Algorithm() {
            String payload = "test payload";
            String result = digestService.createDigest(payload);

            assertTrue(result.startsWith("SHA-512="));

            // Verify it's actually SHA-512 by comparing with direct calculation
            String expected = calculateExpectedDigest(payload);
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Should produce 64-byte digest encoded in Base64")
        void shouldProduce64ByteDigestEncodedInBase64() {
            String payload = "test payload";
            String result = digestService.createDigest(payload);

            String digestPart = result.substring("SHA-512=".length());
            byte[] decodedDigest = Base64
                    .getDecoder()
                    .decode(digestPart);

            // SHA-512 produces 64 bytes (512 bits / 8)
            assertEquals(64, decodedDigest.length);
        }

        @Test
        @DisplayName("Should produce valid Base64 encoding")
        void shouldProduceValidBase64Encoding() {
            String payload = "test payload";
            String result = digestService.createDigest(payload);

            String digestPart = result.substring("SHA-512=".length());

            assertDoesNotThrow(() -> Base64
                    .getDecoder()
                    .decode(digestPart));

            // Verify re-encoding produces same result
            byte[] decoded = Base64
                    .getDecoder()
                    .decode(digestPart);
            String reencoded = Base64
                    .getEncoder()
                    .encodeToString(decoded);
            assertEquals(digestPart, reencoded);
        }
    }
}
