package org.isabel.apis.fiinterface.dto.out;

public record CreateTokenRequestBody(
        String grant_type,
        String scope
) {}
