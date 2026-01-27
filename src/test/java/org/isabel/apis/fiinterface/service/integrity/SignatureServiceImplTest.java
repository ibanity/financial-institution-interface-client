package org.isabel.apis.fiinterface.service.integrity;

import org.isabel.apis.fiinterface.http.dto.Signable;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SignatureServiceImpl Tests")
class SignatureServiceImplTest {

    @TempDir
    Path tempDir;

    private Path privateKeyPath;
    private Clock fixedClock;
    private SignatureServiceImpl signatureService;
    private TestSignable testSignable;

    @BeforeEach
    void setUp()
            throws Exception {
        // Create a test RSA key pair
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();
        PrivateKey privateKey = keyPair.getPrivate();

        // Write private key to temporary file in PKCS#8 format
        privateKeyPath = tempDir.resolve("test-private-key.pem");
        String privateKeyPem = "-----BEGIN PRIVATE KEY-----\n" +
                Base64
                        .getEncoder()
                        .encodeToString(privateKey.getEncoded()) +
                "\n-----END PRIVATE KEY-----";
        Files.writeString(privateKeyPath, privateKeyPem);

        // Create fixed clock for deterministic timestamps
        fixedClock = Clock.fixed(Instant.parse("2023-01-01T12:00:00Z"), ZoneOffset.UTC);

        // Initialize service
        signatureService = new SignatureServiceImpl(
                fixedClock,
                privateKeyPath.toString(),
                "test-key-id"
        );

        // Create test signable object
        testSignable = new TestSignable();
    }

    // Test implementation of Signable interface
    private static class TestSignable implements Signable {
        private String method = "POST";
        private URI uri = URI.create("https://example.com/test");
        private Optional<AuthorizationHeader> authorizationHeader = Optional.empty();
        private String idempotencyKey = "test-idempotency-key";
        private String signature;

        public TestSignable() {}

        public TestSignable(String method) {
            this.method = method;
        }

        public TestSignable(String method, URI uri) {
            this.method = method;
            this.uri = uri;
        }

        @Override
        public String method() {
            return method;
        }

        @Override
        public URI uri() {
            return uri;
        }

        @Override
        public Optional<AuthorizationHeader> authorizationHeader() {
            return authorizationHeader;
        }

        @Override
        public String idempotencyKey() {
            return idempotencyKey;
        }

        @Override
        public String signature() {
            return signature;
        }

        @Override
        public void setSignature(String signature) {
            this.signature = signature;
        }

        @Override
        public boolean toSign() {
            return true;
        }

        public void setAuthorizationHeader(AuthorizationHeader authorizationHeader) {
            this.authorizationHeader = Optional.ofNullable(authorizationHeader);
        }

        public void setIdempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
        }
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should successfully create SignatureServiceImpl with valid parameters")
        void shouldCreateSignatureServiceWithValidParameters() {
            assertDoesNotThrow(() -> new SignatureServiceImpl(
                    fixedClock,
                    privateKeyPath.toString(),
                    "test-key-id"
            ));
        }

        @Test
        @DisplayName("Should throw exception when private key file does not exist")
        void shouldThrowExceptionWhenPrivateKeyFileDoesNotExist() {
            assertThrows(RuntimeException.class, () -> new SignatureServiceImpl(
                    fixedClock,
                    "/non/existent/path/private-key.pem",
                    "test-key-id"
            ));
        }
    }

    @Nested
    @DisplayName("Signing Tests")
    class SigningTests {

        @Test
        @DisplayName("Should sign request without authorization header")
        void shouldSignRequestWithoutAuthorizationHeader() {
            String digest = "SHA-256=test-digest";

            signatureService.sign(testSignable, digest);

            assertNotNull(testSignable.signature());
            assertTrue(testSignable
                               .signature()
                               .contains("keyId=\"test-key-id\""));
            assertTrue(testSignable
                               .signature()
                               .contains("created=\"1672574400\""));
            assertTrue(testSignable
                               .signature()
                               .contains("algorithm=\"hs2019\""));
            assertTrue(testSignable
                               .signature()
                               .contains("headers=\"(request-target) host digest (created) ibanity-idempotency-key\""));
            assertTrue(testSignable
                               .signature()
                               .contains("signature="));
        }

        @Test
        @DisplayName("Should sign request with authorization header")
        void shouldSignRequestWithAuthorizationHeader() {
            String digest = "SHA-256=test-digest";
            testSignable.setAuthorizationHeader(new AuthorizationHeader("Authorization", "Bearer token123"));

            signatureService.sign(testSignable, digest);

            assertNotNull(testSignable.signature());
            assertTrue(testSignable
                               .signature()
                               .contains("keyId=\"test-key-id\""));
            assertTrue(testSignable
                               .signature()
                               .contains("created=\"1672574400\""));
            assertTrue(testSignable
                               .signature()
                               .contains("algorithm=\"hs2019\""));
            assertTrue(testSignable
                               .signature()
                               .contains("headers=\"(request-target) host digest (created) ibanity-idempotency-key " +
                                                 "authorization\""));
            assertTrue(testSignable
                               .signature()
                               .contains("signature="));
        }

        @Test
        @DisplayName("Should generate different signatures for different digests")
        void shouldGenerateDifferentSignaturesForDifferentDigests() {
            String digest1 = "SHA-256=digest1";
            String digest2 = "SHA-256=digest2";

            TestSignable signable1 = new TestSignable();
            TestSignable signable2 = new TestSignable();

            signatureService.sign(signable1, digest1);
            signatureService.sign(signable2, digest2);

            assertNotEquals(signable1.signature(), signable2.signature());
        }

        @Test
        @DisplayName("Should generate different signatures for different request methods")
        void shouldGenerateDifferentSignaturesForDifferentMethods() {
            String digest = "SHA-256=test-digest";

            TestSignable getSignable = new TestSignable("GET");
            TestSignable postSignable = new TestSignable("POST");

            signatureService.sign(getSignable, digest);
            signatureService.sign(postSignable, digest);

            assertNotEquals(getSignable.signature(), postSignable.signature());
        }

        @Test
        @DisplayName("Should generate different signatures for different hosts")
        void shouldGenerateDifferentSignaturesForDifferentHosts() {
            String digest = "SHA-256=test-digest";

            TestSignable signable1 = new TestSignable("POST", URI.create("https://example1.com/test"));
            TestSignable signable2 = new TestSignable("POST", URI.create("https://example2.com/test"));

            signatureService.sign(signable1, digest);
            signatureService.sign(signable2, digest);

            assertNotEquals(signable1.signature(), signable2.signature());
        }

        @Test
        @DisplayName("Should generate different signatures for different paths")
        void shouldGenerateDifferentSignaturesForDifferentPaths() {
            String digest = "SHA-256=test-digest";

            TestSignable signable1 = new TestSignable("POST", URI.create("https://example.com/path1"));
            TestSignable signable2 = new TestSignable("POST", URI.create("https://example.com/path2"));

            signatureService.sign(signable1, digest);
            signatureService.sign(signable2, digest);

            assertNotEquals(signable1.signature(), signable2.signature());
        }

        @Test
        @DisplayName("Should generate different signatures for different idempotency keys")
        void shouldGenerateDifferentSignaturesForDifferentIdempotencyKeys() {
            String digest = "SHA-256=test-digest";

            TestSignable signable1 = new TestSignable();
            signable1.setIdempotencyKey("key1");
            TestSignable signable2 = new TestSignable();
            signable2.setIdempotencyKey("key2");

            signatureService.sign(signable1, digest);
            signatureService.sign(signable2, digest);

            assertNotEquals(signable1.signature(), signable2.signature());
        }
    }

    @Nested
    @DisplayName("Clock Integration Tests")
    class ClockIntegrationTests {

        @Test
        @DisplayName("Should use clock for timestamp generation")
        void shouldUseClockForTimestampGeneration() {
            Clock differentClock = Clock.fixed(Instant.parse("2024-01-01T12:00:00Z"), ZoneOffset.UTC);
            SignatureServiceImpl differentService = new SignatureServiceImpl(
                    differentClock,
                    privateKeyPath.toString(),
                    "test-key-id"
            );

            String digest = "SHA-256=test-digest";
            TestSignable signable1 = new TestSignable();
            TestSignable signable2 = new TestSignable();

            signatureService.sign(signable1, digest);
            differentService.sign(signable2, digest);

            assertNotEquals(signable1.signature(), signable2.signature());
            assertTrue(signable1
                               .signature()
                               .contains("created=\"1672574400\""));
            assertTrue(signable2
                               .signature()
                               .contains("created=\"1704110400\""));
        }
    }
}
