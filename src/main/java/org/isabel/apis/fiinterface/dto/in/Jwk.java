package org.isabel.apis.fiinterface.dto.in;

public record Jwk(
        String e,
        String kid,
        String kty,
        String n
) {}
