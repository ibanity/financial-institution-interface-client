package org.isabel.apis.fiinterface.service.tls;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

/**
 * Utility service for reading and parsing private keys from file system.
 * <p>
 * This service provides functionality to read RSA private keys in PKCS#8 format
 * from PEM-encoded files. The service handles the parsing of PEM format by
 * removing headers, footers, and line separators before decoding the Base64
 * content and creating a PrivateKey instance.
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public class PrivateKeyService {

    /**
     * Reads and parses an RSA private key from the specified file path.
     * <p>
     * This method reads a PEM-encoded RSA private key file in PKCS#8 format,
     * removes the PEM headers and footers, decodes the Base64 content, and
     * creates a PrivateKey instance. The private key file should be in the
     * standard PEM format with "-----BEGIN PRIVATE KEY-----" and
     * "-----END PRIVATE KEY-----" delimiters.
     * </p>
     *
     * @param privateKeyPath the file path to the PEM-encoded private key file, must not be null
     * @return the parsed PrivateKey instance
     * @throws IllegalStateException    if the private key cannot be read or parsed from the specified path
     * @throws IllegalArgumentException if privateKeyPath is null
     */
    public static PrivateKey read(String privateKeyPath) {
        try {
            byte[] privateKey = Files.readAllBytes(
                    Path.of(privateKeyPath)
            );

            String privateKeyAsText = new String(
                    privateKey,
                    Charset.defaultCharset()
            )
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
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Could not read private key from path: " + privateKeyPath,
                    e
            );
        }
    }

}
