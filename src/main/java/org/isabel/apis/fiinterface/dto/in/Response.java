package org.isabel.apis.fiinterface.dto.in;

import java.util.Optional;

public record Response<T>(
        Optional<T> body,
        int statusCode
) {
    public Response(T body, int statusCode) {
        this(
                Optional.ofNullable(body),
                statusCode
        );
    }
}
