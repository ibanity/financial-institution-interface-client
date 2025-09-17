package org.isabel.apis.fiinterface.service.integrity;

import org.isabel.apis.fiinterface.http.dto.Signable;

/**
 * Service interface for signing HTTP requests to ensure message integrity.
 * <p>
 * This service is responsible for applying digital signatures to signable objects
 * using the provided digest. The signature ensures that the message has not been
 * tampered with during transmission and provides authentication of the sender.
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public interface SignatureService {

    /**
     * Signs the provided signable object using the given digest.
     * <p>
     * This method applies a digital signature to the signable object based on the
     * provided digest. The signature is typically added to the HTTP headers to
     * ensure message integrity and authenticity.
     * </p>
     *
     * @param signable the object to be signed, must not be null
     * @param digest   the digest value to use for signing, must not be null or empty
     * @throws IllegalArgumentException if signable is null or digest is null/empty
     */
    void sign(Signable signable, String digest);

}
