package org.isabel.apis.fiinterface.service.integrity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class DigestServiceImpl implements DigestService {

    private static final Logger LOGGER = LogManager.getLogger(DigestServiceImpl.class);
    private static final String DIGEST_ALGORITHM = "SHA-512";

    @Override
    public String createDigest(String payload) {
        LOGGER.debug("# Creating digest");

        MessageDigest md = getDigest();

        md.update(
                payload.getBytes()
        );

        String digest =
                Base64
                        .getEncoder()
                        .encodeToString(
                                md.digest()
                        );

        LOGGER.debug("# Digest created: " + digest);
        
        return DIGEST_ALGORITHM + "=" + digest;
    }

    private MessageDigest getDigest() {
        try {
            return MessageDigest.getInstance(DIGEST_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("Unsupported digest algorithm:" + DIGEST_ALGORITHM);
        }
    }

}
