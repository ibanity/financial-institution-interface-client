package org.isabel.apis.fiinterface.service.authorization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.isabel.apis.fiinterface.dto.in.Response;
import org.isabel.apis.fiinterface.dto.in.Token;
import org.isabel.apis.fiinterface.dto.out.CreateTokenRequestBody;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.http.requestbody.MediaType;
import org.isabel.apis.fiinterface.service.uri.URIService;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.Base64;

import static java.util.Objects.isNull;
import static java.util.Objects.requireNonNull;

public class BearerTokenService implements AuthorizationService {

    // Account for network latency etc.
    private static final int EXPIRY_TIME_BUFFER = 10;
    private static final String GRANT_TYPE = "client_credentials";
    private static final Logger LOGGER = LogManager.getLogger(BearerTokenService.class);

    private final String clientID;
    private final String clientSecret;
    private final String scope;
    private final URIService uriService;
    private final FIInterfaceHTTPClient fiInterfaceHTTPClient;

    private String accessToken;
    private LocalDateTime expiryTime;

    private BearerTokenService(
            URIService uriService,
            String clientID,
            String clientSecret,
            String scope,
            FIInterfaceHTTPClient fiInterfaceHTTPClient
    )
            throws IOException, InterruptedException, URISyntaxException {
        this.uriService = uriService;
        this.clientID = clientID;
        this.clientSecret = clientSecret;
        this.scope = scope;

        this.fiInterfaceHTTPClient = fiInterfaceHTTPClient;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public AuthorizationHeader getAuthorizationHeader()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
        requireNonNull(this.accessToken, "Access token must not be null");

        maybeRefreshToken();

        return new AuthorizationHeader("Authorization", "Bearer " + this.accessToken);
    }

    @Override
    public void refresh()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
        LOGGER.info("# Refreshing access token.");

        Response<Token> tokenResponse = fiInterfaceHTTPClient.post(
                createTokenRequest()
        );

        Token token = tokenResponse
                .body()
                .orElseThrow(
                        () -> new IllegalStateException(
                                "# Empty response body, status code: " + tokenResponse.statusCode()
                        )
                );

        this.accessToken = token.accessToken();

        setExpiryTime(token);

        LOGGER.info("# Access token refreshed, expires at {}", this.expiryTime);
    }

    private void setExpiryTime(Token token) {
        this.expiryTime = LocalDateTime
                .now()
                .plusSeconds(
                        token.expiresIn() - EXPIRY_TIME_BUFFER
                );
    }

    private void maybeRefreshToken()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
        if (isNull(this.expiryTime) || isExpired()) {
            LOGGER.debug("# Access token expired, refreshing token.");

            refresh();
        }
    }

    private boolean isExpired() {
        return LocalDateTime
                .now()
                .isAfter(this.expiryTime);
    }

    private POSTRequest<org.isabel.apis.fiinterface.dto.in.Token> createTokenRequest()
            throws URISyntaxException {
        return POSTRequest
                .<org.isabel.apis.fiinterface.dto.in.Token>builder()
                .withUri(
                        uriService.createTokenURI()
                )
                .withAuthorizationHeader(
                        createFetchTokenAuthorizationHeader()
                )
                .withRequestBody(
                        new CreateTokenRequestBody(GRANT_TYPE, scope)
                )
                .withRequestBodyMediaType(MediaType.URL_ENCODED)
                .withResponseType(org.isabel.apis.fiinterface.dto.in.Token.class)
                .build();
    }

    private AuthorizationHeader createFetchTokenAuthorizationHeader() {
        return new AuthorizationHeader(
                "Authorization",
                "Basic " + base64BasicAuth(clientID, clientSecret)
        );
    }

    private String base64BasicAuth(String clientID, String clientSecret) {
        return Base64
                .getEncoder()
                .encodeToString(
                        (clientID + ":" + clientSecret).getBytes()
                );
    }

    public static class Builder {
        private URIService uriService;
        private String clientID;
        private String clientSecret;
        private String scope;
        private FIInterfaceHTTPClient fiInterfaceHTTPClient;

        private Builder() {}

        public Builder withUriService(URIService uriService) {
            this.uriService = uriService;
            return this;
        }

        public Builder withClientID(String clientID) {
            this.clientID = clientID;
            return this;
        }

        public Builder withClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
            return this;
        }

        public Builder withFiInterfaceHTTPClient(FIInterfaceHTTPClient fiInterfaceHTTPClient) {
            this.fiInterfaceHTTPClient = fiInterfaceHTTPClient;
            return this;
        }

        public Builder withScope(String scope) {
            this.scope = scope;
            return this;
        }

        public BearerTokenService build()
                throws IOException, InterruptedException, URISyntaxException {
            requireNonNull(uriService, "URIService must be configured");
            requireNonNull(clientID, "Client ID must be configured");
            requireNonNull(clientSecret, "Client secret must be configured");
            requireNonNull(scope, "Scope must be configured");
            requireNonNull(fiInterfaceHTTPClient, "HTTP client must be configured");

            return new BearerTokenService(
                    uriService,
                    clientID,
                    clientSecret,
                    scope,
                    fiInterfaceHTTPClient
            );
        }
    }
}
