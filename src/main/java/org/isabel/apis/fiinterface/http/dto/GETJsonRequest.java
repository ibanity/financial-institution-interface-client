package org.isabel.apis.fiinterface.http.dto;

import org.isabel.apis.fiinterface.http.MediaType;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;

import java.net.URI;

import static java.util.Objects.requireNonNull;

public class GETJsonRequest<T> extends HTTPRequest<T> {

    private GETJsonRequest(
            URI uri,
            Class<T> responseType,
            AuthorizationHeader authorizationHeader,
            String idempotencyKey
    ) {
        super(
                uri,
                responseType,
                authorizationHeader,
                MediaType.JSON_API,
                idempotencyKey
        );
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static class Builder<T> {
        private URI uri;
        private Class<T> responseType;
        private AuthorizationHeader authorizationHeader;
        private String idempotencyKey;

        public Builder<T> withUri(URI uri) {
            this.uri = uri;
            return this;
        }

        public Builder<T> withResponseType(Class<T> responseType) {
            this.responseType = responseType;
            return this;
        }

        public Builder<T> withAuthorizationHeader(AuthorizationHeader authorizationHeader) {
            this.authorizationHeader = authorizationHeader;
            return this;
        }

        public Builder<T> withIdempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public GETJsonRequest<T> build() {
            requireNonNull(uri, "URI must be specified");
            requireNonNull(responseType, "Response type must be specified");
            requireNonNull(idempotencyKey, "Idempotency key must be specified");

            return new GETJsonRequest<>(
                    uri,
                    responseType,
                    authorizationHeader,
                    idempotencyKey
            );
        }
    }
}
