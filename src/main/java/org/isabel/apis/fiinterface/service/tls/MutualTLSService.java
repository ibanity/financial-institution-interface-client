package org.isabel.apis.fiinterface.service.tls;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Collection;

import static java.util.Objects.requireNonNull;

/**
 * Service for configuring mutual TLS (Transport Layer Security) authentication.
 * <p>
 * This service handles the loading and configuration of client certificates and private keys
 * required for mutual TLS authentication with the FI Interface API. It creates and configures
 * an SSL context that can be used by HTTP clients to establish secure, authenticated connections.
 * </p>
 * <p>
 * Supported key formats:
 * <ul>
 *   <li>Private keys in PKCS#8 PEM format</li>
 *   <li>Certificate chains in X.509 PEM format</li>
 * </ul>
 * Make sure that the private key is not protected by a passphrase. If needed, convert it to an unencrypted format with
 * tools like OpenSSL.
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public class MutualTLSService {

    private static final Logger LOGGER = LogManager.getLogger(MutualTLSService.class);
    private static final String TLS_PROTOCOL = "TLS";

    private final String privateKeyPath;
    private final String publicKeyPath;
    private final String password;

    private MutualTLSService(
            String privateKeyPath,
            String publicKeyPath,
            String password
    ) {
        this.privateKeyPath = privateKeyPath;
        this.publicKeyPath = publicKeyPath;
        this.password = password;
    }

    /**
     * Creates a new builder instance for constructing MutualTLSService.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Loads the private key and certificate chain, then creates a configured SSL context.
     * <p>
     * This method performs the following operations:
     * <ol>
     *   <li>Reads and parses the private key from the specified file</li>
     *   <li>Reads and parses the certificate chain from the specified file</li>
     *   <li>Creates a JKS keystore and adds the key and certificate chain</li>
     *   <li>Initializes a KeyManagerFactory with the keystore</li>
     *   <li>Creates and initializes an SSL context for TLS connections</li>
     * </ol>
     * </p>
     *
     * @return configured SSL context ready for mutual TLS authentication
     * @throws UncheckedIOException if an I/O error occurs while reading key files
     * @throws RuntimeException     if any cryptographic operation fails
     */
    public SSLContext loadKeys() {
        try {
            LOGGER.info("# Loading keys from: {}, {}", privateKeyPath, publicKeyPath);

            final Key privateKey = readPrivateKey(privateKeyPath);
            LOGGER.info("# Private key loaded");

            final Collection<? extends Certificate> publicKeyChain = readChain(publicKeyPath);
            LOGGER.info(
                    "# Public key chain loaded with {} certificate(s)",
                    publicKeyChain.size()
            );

            KeyStore keyStore = createKeyStore(privateKey, publicKeyChain, password);

            LOGGER.info("# Key store created");

            KeyManagerFactory keyManagerFactory =
                    createKeyManagerFactory(keyStore, password);

            LOGGER.info("# Key manager factory created");

            SSLContext sslContext = SSLContext.getInstance(TLS_PROTOCOL);

            sslContext.init(
                    keyManagerFactory.getKeyManagers(),
                    null,
                    new java.security.SecureRandom()
            );

            LOGGER.info("# SSL context initialized");

            return sslContext;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException
                 | InvalidKeySpecException
                 | CertificateException
                 | KeyStoreException
                 | UnrecoverableKeyException
                 | KeyManagementException e) {
            throw new RuntimeException(e);
        }
    }

    private Key readPrivateKey(String privateKeyPath)
            throws InvalidKeySpecException, NoSuchAlgorithmException, IOException {
        byte[] privateKey = Files.readAllBytes(Path.of(privateKeyPath));

        String privateKeyAsText = new String(privateKey, Charset.defaultCharset())
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replaceAll(System.lineSeparator(), "")
                .replace("-----END PRIVATE KEY-----", "");

        byte[] decoded = Base64
                .getDecoder()
                .decode(privateKeyAsText);

        return KeyFactory
                .getInstance("RSA")
                .generatePrivate(
                        new PKCS8EncodedKeySpec(decoded)
                );
    }

    private Collection<? extends Certificate> readChain(String publicKeyPath)
            throws CertificateException, IOException {
        byte[] publicKey = Files.readAllBytes(
                Path.of(publicKeyPath)
        );

        return CertificateFactory
                .getInstance("X.509")
                .generateCertificates(
                        new ByteArrayInputStream(publicKey)
                );
    }

    private KeyStore createKeyStore(
            Key key,
            Collection<? extends Certificate> chain,
            String password
    )
            throws NoSuchAlgorithmException, CertificateException, IOException, KeyStoreException {
        KeyStore clientKeyStore = KeyStore.getInstance("jks");

        clientKeyStore.load(null, null);

        clientKeyStore.setKeyEntry(
                "ibanity-mtls",
                key,
                password.toCharArray(),
                chain.toArray(
                        new Certificate[0]
                )
        );

        return clientKeyStore;
    }

    private KeyManagerFactory createKeyManagerFactory(KeyStore keyStore, String password)
            throws NoSuchAlgorithmException, UncheckedIOException, KeyStoreException, UnrecoverableKeyException {
        KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance("SunX509");

        keyManagerFactory.init(
                keyStore,
                password.toCharArray()
        );

        return keyManagerFactory;
    }

    /**
     * Builder class for constructing MutualTLSService instances.
     * <p>
     * This builder ensures all required paths and credentials are provided
     * before creating the service instance.
     * </p>
     */
    public static class Builder {
        private String privateKeyPath;
        private String publicKeyPath;
        private String password;

        private Builder() {}

        /**
         * Sets the path to the private key file.
         * <p>
         * The private key must be in PKCS#8 PEM format.
         * </p>
         *
         * @param privateKeyPath path to the private key file
         * @return this builder instance
         */
        public Builder withPrivateKeyPath(String privateKeyPath) {
            this.privateKeyPath = privateKeyPath;
            return this;
        }

        /**
         * Sets the path to the certificate chain file.
         * <p>
         * The certificate chain must be in X.509 PEM format.
         * </p>
         *
         * @param publicKeyPath path to the certificate chain file
         * @return this builder instance
         */
        public Builder withPublicKeyPath(String publicKeyPath) {
            this.publicKeyPath = publicKeyPath;
            return this;
        }

        /**
         * Sets the password for keystore protection.
         * <p>
         * This password is used to protect the private key entry in the keystore.
         * </p>
         *
         * @param password the keystore password
         * @return this builder instance
         */
        public Builder withPassword(String password) {
            this.password = password;
            return this;
        }

        /**
         * Builds the MutualTLSService instance.
         * <p>
         * All required fields must be set before calling this method.
         * </p>
         *
         * @return a new MutualTLSService instance
         * @throws NullPointerException if any required field is null
         */
        public MutualTLSService build() {
            requireNonNull(privateKeyPath, "Private key path must be configured");
            requireNonNull(publicKeyPath, "Public key path must be configured");
            requireNonNull(password, "Password must be configured");

            return new MutualTLSService(
                    privateKeyPath, publicKeyPath, password
            );
        }
    }
}
