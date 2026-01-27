package org.isabel.apis.fiinterface.http.dto;

import org.isabel.apis.fiinterface.http.MediaType;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;

import java.io.InputStream;
import java.net.URI;

import static java.util.Objects.requireNonNull;

public class GETXmlRequest extends HTTPRequest<InputStream> {

    private GETXmlRequest(
            URI uri,
            AuthorizationHeader authorizationHeader,
            String idempotencyKey
    ) {
        super(
                uri,
                InputStream.class,
                authorizationHeader,
                MediaType.WILDCARD,
                idempotencyKey
        );
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private URI uri;
        private AuthorizationHeader authorizationHeader;
        private String idempotencyKey;

        public Builder withUri(URI uri) {
            this.uri = uri;
            return this;
        }

        public Builder withAuthorizationHeader(AuthorizationHeader authorizationHeader) {
            this.authorizationHeader = authorizationHeader;
            return this;
        }

        public Builder withIdempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public GETXmlRequest build() {
            requireNonNull(uri, "URI must be specified");
            requireNonNull(idempotencyKey, "Idempotency key must be specified");

            return new GETXmlRequest(
                    uri,
                    authorizationHeader,
                    idempotencyKey
            );
        }
    }

}
