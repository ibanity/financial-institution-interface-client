package org.isabel.apis.fiinterface.service.tls;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MutualTLSService}.
 * <p>
 * These tests verify that the SSLContext returned from the loadKeys method
 * contains the correct keys with the correct password.
 * </p>
 *
 * @author Kevin Strijbos
 */
class MutualTLSServiceTest {

    // Test PEM data that will cause parsing failures (for error testing)
    private static final String INVALID_PRIVATE_KEY_PEM = """
            -----BEGIN PRIVATE KEY-----
            INVALID_CONTENT_HERE
            -----END PRIVATE KEY-----
            """;
    private static final String VALID_PRIVATE_KEY_PEM = """
            -----BEGIN PRIVATE KEY-----
            MIIEwAIBADANBgkqhkiG9w0BAQEFAASCBKowggSmAgEAAoIBAQCwUO9yMGXNz0lM
            ajXnzpGGc5A4NZ3LsKBzn4AVxtpjttLhXpSJfj/1sybwHuieCxtozhbPJjfQODkN
            BABtTzlgWT4vS5ZR3J6uGhqOJOlrmCYXHRfh7EmHoe/cqAvg/Zp11Hi0Voq/rNu1
            IoFxYIkJyld4neTXz7wbNSOuKQbQWI3rfCUFwOiY0x039CCyEpgUAoGjKCG49VuQ
            wu96XiFZCOUmivr5ll49z2uoFGG/OtYSi8FZQQ3BUkEbCysKGtyl9xm/g+SAGFPf
            F5ntsUEYX/PQw4zWhgZJeQxHXQsIUCcaiaCzTWRJ0An5RBdva2W7LvCmL8Ncdfl/
            OBxE1BLrAgMBAAECggEBAJl/3Pas6/Sh4k6EqSmGzWsgcQ5+n0IWI5qF4h0TYk4t
            fKp4jRimsUhXEC88uYfeY556zaDKxQyh5glO0pBXyLv49gp25Aeg6wTn9PaLbCwf
            6gl1arVl4R4T/Z89LhpSr4al0/As5963vw+TWt46DRRY9I4t6G16jWmiec3GKgh3
            nMKmxl+v0dbLhpqihFXqUHpKU2g/zT+TEtUy2GLv6anRm7nROrDfuCRq2/hXGkV8
            ztSDxTaU+lZnrgBEtR1xgrDAsuu1HfXP7E2VnqqJpDO1QrlJ9QuE4ADaL8SwFz7X
            Nj8ArNjx5SSd+Rk/YIDCyAS19IJEvk0bB1edOeFrUgECgYEA58NEZ5OIOLgcGJ7L
            ntHLiX52uFMhYd5nK81ljhflZkBqVoToFcAoPLKfH9D/g/a8234N3Aodkuu/U4rp
            Fl7Jof6NEY1LmAS7jL3Kwnf7AQSrC0GkaLQlYZngieK0BoIYnrRGwP+WP7BqeV+c
            aoSf0r+nzs6Q9Bt8eJx3bytvvgMCgYEAwsFBmz7dSumg6yhDyrRG4nwn8COTEo6+
            oihrGlv5LUTc2GEcjsfiiFPBBXjzwoTDYSknxuVY9WYl7q0NTz1OgCK7kWa7xeZo
            1DT2NYC67Bh5XcwV40i9fJoVx1DY2PP9Sfyg3Uow5+h+jsXpLNhCRiJyWAGTUh34
            sZ5jjxjwFvkCgYEAtRudP8dFIvWUVxT4D3LoN9iQU3f61SzjuJH4MzKvO9lIf7W6
            WwzfJJd8y3MZyPiuGmOF1xY8iAwbZeBeRvHpZOKzQC0HDpNcMB477P2vMtuAAfrY
            zE1CDOQfWADFJ3TQYmyEAdt4gOqOOayiYYakEh9ctbosAeXcva+fkUsDNhsCgYEA
            suLaRSPgFeA0m+tXIYinl38dHBlBDQmqlr3zarnSTb9z7xh8J7X4IOp1YHZxyFk0
            MTmhPLMLHBUggHPZxs/0HARLL0oi7asu3MRs5kYA672rNPmxnRwCWMIbgQGEvPqX
            y+7NP5XXCBzoqnGlNTjK3yrixm1kCUhYV6W5owXv+dkCgYEAtnH0ZUFT2xoeMTaK
            BwCBnsJVd4K6kua01t0J/ic0s6YzPdIUIdem0dSyKBy1eXjy6RO1xm/6LTSaQNEn
            867TAOFXIVq9ZjSQeWnSgpjRyqMYpKEuBjBDxpbkU52W4EIjG2NjW8E/iHGhjRQl
            quarnNSr4w5ebDoSN21R0FQQG4Y=
            -----END PRIVATE KEY-----
            """.trim();
    private static final String INVALID_CERTIFICATE_PEM = """
            -----BEGIN CERTIFICATE-----
            INVALID_CONTENT_HERE
            -----END CERTIFICATE-----
            """;
    private static final String PASSWORD = "test-password";
    @TempDir
    Path tempDir;
    private Path invalidPrivateKeyPath;
    private Path validPrivateKeyPath;
    private Path invalidPublicKeyPath;

    @BeforeEach
    void setUp()
            throws IOException {
        invalidPrivateKeyPath = tempDir.resolve("invalid-private-key.pem");
        validPrivateKeyPath = tempDir.resolve("valid-private-key.pem");
        invalidPublicKeyPath = tempDir.resolve("invalid-public-key.pem");

        Files.writeString(invalidPrivateKeyPath, INVALID_PRIVATE_KEY_PEM);
        Files.writeString(validPrivateKeyPath, VALID_PRIVATE_KEY_PEM);
        Files.writeString(invalidPublicKeyPath, INVALID_CERTIFICATE_PEM);
    }

    @Nested
    @DisplayName("Builder Tests")
    class BuilderTests {

        @Test
        @DisplayName("Should create MutualTLSService with all required fields")
        void shouldCreateMutualTLSServiceWithAllRequiredFields() {
            MutualTLSService service = MutualTLSService
                    .builder()
                    .withPrivateKeyPath(invalidPrivateKeyPath.toString())
                    .withPublicKeyPath(invalidPublicKeyPath.toString())
                    .withPassword(PASSWORD)
                    .build();

            assertNotNull(service);
        }

        @Test
        @DisplayName("Should throw NullPointerException when private key path is missing")
        void shouldThrowNullPointerExceptionWhenPrivateKeyPathIsMissing() {
            MutualTLSService.Builder builder = MutualTLSService
                    .builder()
                    .withPublicKeyPath(invalidPublicKeyPath.toString())
                    .withPassword(PASSWORD);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Private key path must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when public key path is missing")
        void shouldThrowNullPointerExceptionWhenPublicKeyPathIsMissing() {
            MutualTLSService.Builder builder = MutualTLSService
                    .builder()
                    .withPrivateKeyPath(invalidPrivateKeyPath.toString())
                    .withPassword(PASSWORD);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Public key path must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when password is missing")
        void shouldThrowNullPointerExceptionWhenPasswordIsMissing() {
            MutualTLSService.Builder builder = MutualTLSService
                    .builder()
                    .withPrivateKeyPath(invalidPrivateKeyPath.toString())
                    .withPublicKeyPath(invalidPublicKeyPath.toString());

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Password must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should support method chaining in builder pattern")
        void shouldSupportMethodChainingInBuilderPattern() {
            MutualTLSService.Builder builder = MutualTLSService.builder();

            assertSame(builder, builder.withPrivateKeyPath(invalidPrivateKeyPath.toString()));
            assertSame(builder, builder.withPublicKeyPath(invalidPublicKeyPath.toString()));
            assertSame(builder, builder.withPassword(PASSWORD));

            MutualTLSService service = builder.build();
            assertNotNull(service);
        }

        @Test
        @DisplayName("Should create builder instance via static method")
        void shouldCreateBuilderInstanceViaStaticMethod() {
            MutualTLSService.Builder builder = MutualTLSService.builder();
            assertNotNull(builder);
        }
    }

    @Nested
    @DisplayName("SSL Context Loading Tests")
    class SSLContextLoadingTests {

        @Test
        @DisplayName("Should throw IllegalStateException when private key file does not exist")
        void shouldThrowIllegalStateExceptionWhenPrivateKeyFileDoesNotExist() {
            MutualTLSService service = MutualTLSService
                    .builder()
                    .withPrivateKeyPath("/non-existent/private-key.pem")
                    .withPublicKeyPath(invalidPublicKeyPath.toString())
                    .withPassword(PASSWORD)
                    .build();

            assertThrows(IllegalStateException.class, service::loadKeys);
        }

        @Test
        @DisplayName("Should throw UncheckedIOException when public key file does not exist")
        void shouldThrowUncheckedIOExceptionWhenPublicKeyFileDoesNotExist() {
            MutualTLSService service = MutualTLSService
                    .builder()
                    .withPrivateKeyPath(validPrivateKeyPath.toString())
                    .withPublicKeyPath("/non-existent/public-key.pem")
                    .withPassword(PASSWORD)
                    .build();

            assertThrows(UncheckedIOException.class, service::loadKeys);
        }
    }
}
