package org.isabel.apis.fiinterface.service.integrity;

/**
 * Service interface for creating message digests to ensure message integrity.
 * <p>
 * This service is responsible for generating cryptographic hash digests from payloads.
 * The digest is used to verify that the message content has not been altered during
 * transmission and provides a foundation for digital signature processes.
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public interface DigestService {

    /**
     * Creates a cryptographic digest from the provided payload.
     * <p>
     * This method generates a hash digest of the input payload using a cryptographic
     * hash function. The resulting digest can be used for mesZsage integrity verification
     * and as input for digital signature algorithms.
     * </p>
     *
     * @param payload the message payload to create a digest for, must not be null
     * @return the calculated digest as a string representation
     * @throws IllegalArgumentException if payload is null
     */
    String createDigest(String payload);
}
