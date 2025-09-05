package org.isabel.apis.fiinterface.dto.in;

import java.time.LocalDateTime;

public record Signature(
        String id,
        Attributes attributes) {

    public static record Attributes(
            LocalDateTime datetime,
            String signatureToken,
            String signatureType,
            String signer,
            String signerExternalReference) {
    }
}
