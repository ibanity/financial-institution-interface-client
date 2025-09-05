package org.isabel.apis.fiinterface.http.dto;

import org.isabel.apis.fiinterface.http.requestbody.MediaType;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;

import java.net.URI;

import static java.util.Objects.requireNonNull;

public record POSTRequest<T>(
        URI uri,
        Object requestBody,
        MediaType requestBodyMediaType,
        Class<T> responseType,
        AuthorizationHeader authorizationHeader
) {

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static class Builder<T> {
        private URI uri;
        private Object requestBody;
        private MediaType requestBodyMediaType;
        private Class<T> responseType;
        private AuthorizationHeader authorizationHeader;

        private Builder() {}

        public Builder<T> withUri(URI uri) {
            this.uri = uri;
            return this;
        }

        public Builder<T> withRequestBody(Object requestBody) {
            this.requestBody = requestBody;
            return this;
        }

        public Builder<T> withRequestBodyMediaType(MediaType requestBodyMediaType) {
            this.requestBodyMediaType = requestBodyMediaType;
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

        public POSTRequest<T> build() {
            requireNonNull(uri, "uri must not be null");
            requireNonNull(requestBody, "requestBody must not be null");
            requireNonNull(requestBodyMediaType, "requestBodyMediaType must not be null");
            requireNonNull(responseType, "responseType must not be null");

            return new POSTRequest<>(
                    uri,
                    requestBody,
                    requestBodyMediaType,
                    responseType,
                    authorizationHeader
            );
        }
    }
}
