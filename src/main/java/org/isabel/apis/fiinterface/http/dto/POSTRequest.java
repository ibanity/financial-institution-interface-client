package org.isabel.apis.fiinterface.http.dto;

import org.isabel.apis.fiinterface.http.MediaType;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;

import java.net.URI;

import static java.util.Objects.requireNonNull;

public class POSTRequest<T> extends HTTPRequest<T> implements Signable {

    private static final String POST_METHOD = "POST";

    private final Object requestBody;
    private final MediaType requestBodyMediaType;

    private final boolean toSign;

    private String signature;

    private POSTRequest(
            URI uri,
            Object requestBody,
            MediaType requestBodyMediaType,
            Class<T> responseType,
            AuthorizationHeader authorizationHeader,
            MediaType acceptHeaderValue,
            String idempotencyKey,
            boolean toSign
    ) {
        super(
                uri,
                responseType,
                authorizationHeader,
                acceptHeaderValue,
                idempotencyKey
        );

        this.requestBody = requestBody;
        this.requestBodyMediaType = requestBodyMediaType;
        this.toSign = toSign;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    @Override
    public void setSignature(String signature) {
        this.signature = signature;
    }

    @Override
    public String method() {
        return POST_METHOD;
    }

    @Override
    public String signature() {
        return signature;
    }

    @Override
    public boolean toSign() {
        return toSign;
    }

    public Object requestBody() {
        return requestBody;
    }

    public MediaType requestBodyMediaType() {
        return requestBodyMediaType;
    }

    public static class Builder<T> {
        private URI uri;
        private Object requestBody;
        private MediaType requestBodyMediaType;
        private Class<T> responseType;
        private AuthorizationHeader authorizationHeader;
        private MediaType acceptHeaderValue;
        private String idempotencyKey;
        private boolean toSign;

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

        public Builder<T> withAcceptHeaderValue(MediaType acceptHeaderValue) {
            this.acceptHeaderValue = acceptHeaderValue;
            return this;
        }

        public Builder<T> withIdempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public Builder<T> toSign(boolean toSign) {
            this.toSign = toSign;
            return this;
        }

        public POSTRequest<T> build() {
            requireNonNull(uri, "uri must not be null");
            requireNonNull(requestBody, "requestBody must not be null");
            requireNonNull(requestBodyMediaType, "requestBodyMediaType must not be null");
            requireNonNull(responseType, "responseType must not be null");
            requireNonNull(acceptHeaderValue, "acceptHeaderValue must not be null");
            requireNonNull(idempotencyKey, "idempotencyKey must not be null");

            return new POSTRequest<>(
                    uri,
                    requestBody,
                    requestBodyMediaType,
                    responseType,
                    authorizationHeader,
                    acceptHeaderValue,
                    idempotencyKey,
                    toSign
            );
        }
    }
}
