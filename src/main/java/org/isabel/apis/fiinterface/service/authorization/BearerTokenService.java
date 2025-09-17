package org.isabel.apis.fiinterface.service.authorization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.isabel.apis.fiinterface.dto.in.Response;
import org.isabel.apis.fiinterface.dto.in.Token;
import org.isabel.apis.fiinterface.dto.out.CreateTokenRequestBody;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.MediaType;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.service.uri.URIService;

import java.io.IOException;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

import static java.util.Objects.isNull;
import static java.util.Objects.requireNonNull;

/**
 * Bearer token service implementation for OAuth 2.0 client credentials flow.
 * <p>
 * This service manages OAuth 2.0 bearer tokens for API authentication using the client credentials grant type.
 * It automatically handles token refresh when tokens expire and provides authorization headers for HTTP requests.
 * The service uses Basic authentication with client credentials to obtain access tokens from the authorization server.
 * </p>
 * <p>
 * Token expiry is managed automatically with a buffer time to account for network latency.
 * The service will refresh tokens before they expire to ensure continuous API access.
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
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

    /**
     * Creates a new builder instance for constructing a BearerTokenService.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Returns a Bearer token authorization header. If the current token is expired,
     * a new token will be automatically requested before returning the header.
     * </p>
     *
     * @return authorization header with Bearer token
     * @throws IOException             if an I/O error occurs during token refresh
     * @throws InterruptedException    if the token refresh is interrupted
     * @throws URISyntaxException      if URI construction fails during token refresh
     * @throws FIInterfaceAPIException if the token request fails
     */
    @Override
    public AuthorizationHeader getAuthorizationHeader()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
        requireNonNull(this.accessToken, "Access token must not be null");

        maybeRefreshToken();

        return new AuthorizationHeader("Authorization", "Bearer " + this.accessToken);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Requests a new access token from the authorization server using the client credentials grant type.
     * The token expiry time is calculated and stored for automatic refresh management.
     * </p>
     *
     * @throws IOException             if an I/O error occurs during the token request
     * @throws InterruptedException    if the token request is interrupted
     * @throws URISyntaxException      if URI construction fails
     * @throws FIInterfaceAPIException if the token request fails
     */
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

    private POSTRequest<Token> createTokenRequest()
            throws URISyntaxException {
        return POSTRequest
                .<Token>builder()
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
                .withResponseType(Token.class)
                .withAcceptHeaderValue(MediaType.JSON)
                .withIdempotencyKey(
                        UUID
                                .randomUUID()
                                .toString()
                )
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

    /**
     * Builder class for constructing BearerTokenService instances.
     * <p>
     * This builder follows the builder pattern and ensures all required
     * OAuth 2.0 client credentials and dependencies are provided before creating the service instance.
     * </p>
     */
    public static class Builder {
        private URIService uriService;
        private String clientID;
        private String clientSecret;
        private String scope;
        private FIInterfaceHTTPClient fiInterfaceHTTPClient;

        private Builder() {}

        /**
         * Sets the URI service for constructing API endpoints.
         *
         * @param uriService the URI service to use
         * @return this builder instance
         */
        public Builder withUriService(URIService uriService) {
            this.uriService = uriService;
            return this;
        }

        /**
         * Sets the OAuth 2.0 client identifier.
         *
         * @param clientID the client identifier
         * @return this builder instance
         */
        public Builder withClientID(String clientID) {
            this.clientID = clientID;
            return this;
        }

        /**
         * Sets the OAuth 2.0 client secret.
         *
         * @param clientSecret the client secret
         * @return this builder instance
         */
        public Builder withClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
            return this;
        }

        /**
         * Sets the HTTP client for making token requests.
         *
         * @param fiInterfaceHTTPClient the HTTP client to use
         * @return this builder instance
         */
        public Builder withFiInterfaceHTTPClient(FIInterfaceHTTPClient fiInterfaceHTTPClient) {
            this.fiInterfaceHTTPClient = fiInterfaceHTTPClient;
            return this;
        }

        /**
         * Sets the OAuth 2.0 scope for token requests.
         *
         * @param scope the scope string
         * @return this builder instance
         */
        public Builder withScope(String scope) {
            this.scope = scope;
            return this;
        }

        /**
         * Builds the BearerTokenService instance.
         * <p>
         * All required fields must be set before calling this method.
         * </p>
         *
         * @return a new BearerTokenService instance
         * @throws IOException          if an I/O error occurs during initialization
         * @throws InterruptedException if the initialization is interrupted
         * @throws URISyntaxException   if URI construction fails
         * @throws NullPointerException if any required field is null
         */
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
