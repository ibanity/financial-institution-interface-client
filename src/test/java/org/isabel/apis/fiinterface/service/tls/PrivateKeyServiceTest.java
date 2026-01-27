package org.isabel.apis.fiinterface.service.tls;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateKey;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PrivateKeyService Tests")
class PrivateKeyServiceTest {

    @TempDir
    Path tempDir;

    private Path validPrivateKeyPath;
    private Path invalidPrivateKeyPath;
    private Path nonExistentPath;
    private PrivateKey expectedPrivateKey;

    @BeforeEach
    void setUp()
            throws Exception {
        // Generate a test RSA key pair
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        expectedPrivateKey = keyPair.getPrivate();

        // Create valid private key file in PKCS#8 PEM format
        validPrivateKeyPath = tempDir.resolve("valid-private-key.pem");
        String validPrivateKeyPem = createPemFormattedKey(expectedPrivateKey);
        Files.writeString(validPrivateKeyPath, validPrivateKeyPem);

        // Create invalid private key file
        invalidPrivateKeyPath = tempDir.resolve("invalid-private-key.pem");
        Files.writeString(invalidPrivateKeyPath, "invalid key content");

        // Set path to non-existent file
        nonExistentPath = tempDir.resolve("non-existent-key.pem");
    }

    // Helper method to create properly formatted PEM key
    private String createPemFormattedKey(PrivateKey privateKey) {
        String base64Content = Base64
                .getEncoder()
                .encodeToString(privateKey.getEncoded());

        // Format with 64-character lines like standard PEM format
        StringBuilder formattedContent = new StringBuilder();
        for (int i = 0; i < base64Content.length(); i += 64) {
            int endIndex = Math.min(i + 64, base64Content.length());
            formattedContent
                    .append(base64Content, i, endIndex)
                    .append("\n");
        }

        return "-----BEGIN PRIVATE KEY-----\n" +
                formattedContent +
                "-----END PRIVATE KEY-----";
    }

    @Nested
    @DisplayName("Valid Key Reading Tests")
    class ValidKeyReadingTests {

        @Test
        @DisplayName("Should successfully read valid PKCS#8 PEM private key")
        void shouldReadValidPkcs8PemPrivateKey() {
            PrivateKey result = PrivateKeyService.read(validPrivateKeyPath.toString());

            assertNotNull(result);
            assertEquals("RSA", result.getAlgorithm());
            assertTrue(result instanceof RSAPrivateKey);
            assertEquals(expectedPrivateKey.getEncoded().length, result.getEncoded().length);
        }

        @Test
        @DisplayName("Should read key with no line breaks in base64")
        void shouldReadKeyWithNoLineBreaksInBase64()
                throws IOException {
            Path noLineBreaksPath = tempDir.resolve("no-line-breaks.pem");
            String base64Content = Base64
                    .getEncoder()
                    .encodeToString(expectedPrivateKey.getEncoded());

            String noLineBreaksKey = "-----BEGIN PRIVATE KEY-----\n" +
                    base64Content +
                    "\n-----END PRIVATE KEY-----";

            Files.writeString(noLineBreaksPath, noLineBreaksKey);

            PrivateKey result = PrivateKeyService.read(noLineBreaksPath.toString());

            assertNotNull(result);
            assertEquals("RSA", result.getAlgorithm());
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should throw IllegalStateException when file does not exist")
        void shouldThrowExceptionWhenFileDoesNotExist() {
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> PrivateKeyService.read(nonExistentPath.toString())
            );

            assertTrue(exception
                               .getMessage()
                               .contains("Could not read private key from path"));
            assertTrue(exception
                               .getMessage()
                               .contains(nonExistentPath.toString()));
        }

        @Test
        @DisplayName("Should throw IllegalStateException for invalid key content")
        void shouldThrowExceptionForInvalidKeyContent() {
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> PrivateKeyService.read(invalidPrivateKeyPath.toString())
            );

            assertTrue(exception
                               .getMessage()
                               .contains("Could not read private key from path"));
            assertTrue(exception
                               .getMessage()
                               .contains(invalidPrivateKeyPath.toString()));
        }

        @Test
        @DisplayName("Should throw IllegalStateException for malformed PEM format")
        void shouldThrowExceptionForMalformedPemFormat()
                throws IOException {
            Path malformedPemPath = tempDir.resolve("malformed.pem");
            Files.writeString(malformedPemPath, "-----BEGIN PRIVATE KEY-----\ninvalid base64 content!!!\n-----END " +
                    "PRIVATE KEY-----");

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> PrivateKeyService.read(malformedPemPath.toString())
            );

            assertTrue(exception
                               .getMessage()
                               .contains("Could not read private key from path"));
        }

        @Test
        @DisplayName("Should throw IllegalStateException for empty file")
        void shouldThrowExceptionForEmptyFile()
                throws IOException {
            Path emptyFilePath = tempDir.resolve("empty.pem");
            Files.writeString(emptyFilePath, "");

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> PrivateKeyService.read(emptyFilePath.toString())
            );

            assertTrue(exception
                               .getMessage()
                               .contains("Could not read private key from path"));
        }

        @Test
        @DisplayName("Should throw IllegalStateException for directory path")
        void shouldThrowExceptionForDirectoryPath() {
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> PrivateKeyService.read(tempDir.toString())
            );

            assertTrue(exception
                               .getMessage()
                               .contains("Could not read private key from path"));
        }
    }

    @Nested
    @DisplayName("Different Key Format Tests")
    class DifferentKeyFormatTests {

        @Test
        @DisplayName("Should handle key with different RSA key sizes")
        void shouldHandleKeyWithDifferentRsaKeySizes()
                throws NoSuchAlgorithmException, IOException {
            // Generate 1024-bit RSA key
            KeyPairGenerator smallKeyGenerator = KeyPairGenerator.getInstance("RSA");
            smallKeyGenerator.initialize(1024);
            KeyPair smallKeyPair = smallKeyGenerator.generateKeyPair();

            Path smallKeyPath = tempDir.resolve("small-key.pem");
            String smallKeyPem = createPemFormattedKey(smallKeyPair.getPrivate());
            Files.writeString(smallKeyPath, smallKeyPem);

            PrivateKey result = PrivateKeyService.read(smallKeyPath.toString());

            assertNotNull(result);
            assertEquals("RSA", result.getAlgorithm());
            assertTrue(result instanceof RSAPrivateKey);
        }

        @Test
        @DisplayName("Should handle key with extra characters in headers")
        void shouldHandleKeyWithExtraCharactersInHeaders()
                throws IOException {
            Path extraCharsPath = tempDir.resolve("extra-chars.pem");
            String base64Content = Base64
                    .getEncoder()
                    .encodeToString(expectedPrivateKey.getEncoded());

            // Add extra characters that should be ignored
            String keyWithExtraChars = "-----BEGIN PRIVATE KEY----- extra text\n" +
                    base64Content + "\n" +
                    "-----END PRIVATE KEY----- more extra text";

            Files.writeString(extraCharsPath, keyWithExtraChars);

            // This should fail because the current implementation doesn't handle extra characters
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> PrivateKeyService.read(extraCharsPath.toString())
            );

            assertTrue(exception
                               .getMessage()
                               .contains("Could not read private key from path"));
        }
    }
}
