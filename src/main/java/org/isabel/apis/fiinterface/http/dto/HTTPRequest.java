package org.isabel.apis.fiinterface.http.dto;

import org.isabel.apis.fiinterface.http.MediaType;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;

import java.net.URI;
import java.util.Optional;

public abstract class HTTPRequest<T> {

    private final URI uri;
    private final Class<T> responseType;
    private final AuthorizationHeader authorizationHeader;
    private final MediaType acceptHeaderValue;
    private final String idempotencyKey;

    protected HTTPRequest(
            URI uri,
            Class<T> responseType,
            AuthorizationHeader authorizationHeader,
            MediaType acceptHeaderValue,
            String idempotencyKey
    ) {
        this.uri = uri;
        this.responseType = responseType;
        this.authorizationHeader = authorizationHeader;
        this.acceptHeaderValue = acceptHeaderValue;
        this.idempotencyKey = idempotencyKey;
    }

    public URI uri() {
        return uri;
    }

    public Class<T> responseType() {
        return responseType;
    }

    public Optional<AuthorizationHeader> authorizationHeader() {
        return Optional.ofNullable(authorizationHeader);
    }

    public MediaType acceptHeaderValue() {
        return acceptHeaderValue;
    }

    public String idempotencyKey() {
        return idempotencyKey;
    }

}

