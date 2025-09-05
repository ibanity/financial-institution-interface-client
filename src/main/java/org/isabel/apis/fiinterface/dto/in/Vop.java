package org.isabel.apis.fiinterface.dto.in;

import java.time.LocalDateTime;

public record Vop(
        String id,
        Attributes attributes
) {

    public static record Attributes(
            LocalDateTime datetime,
            String iban,
            String name,
            String requestId,
            String result
    ) {}
}
