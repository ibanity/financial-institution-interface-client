package org.isabel.apis.fiinterface;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.requestbody.JSONRequestBodyCreator;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreatorFactory;
import org.isabel.apis.fiinterface.http.requestbody.URLEncodedRequestBodyCreator;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService;
import org.isabel.apis.fiinterface.service.authorization.BearerTokenService;
import org.isabel.apis.fiinterface.service.integrity.DigestService;
import org.isabel.apis.fiinterface.service.integrity.DigestServiceImpl;
import org.isabel.apis.fiinterface.service.integrity.SignatureService;
import org.isabel.apis.fiinterface.service.integrity.SignatureServiceImpl;
import org.isabel.apis.fiinterface.service.uri.URIService;
import org.isabel.apis.fiinterface.service.uri.URIServiceImpl;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URISyntaxException;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static java.util.Objects.isNull;
import static java.util.Objects.requireNonNull;

/**
 * Provides default implementations and configurations for the FI Interface API components.
 * This class acts as a factory for creating preconfigured instances of various services
 * and components needed for API operations, including HTTP clients, authorization services,
 * and utility services.
 *
 * @author Kevin Strijbos
 */
public class APIDefaults {

    private static final String DEFAULT_SCOPE = "psp.instant_payment_api";

    private URIService defaultURIService;
    private FIInterfaceHTTPClient defaultFIInterfaceHTTPClient;
    private AuthorizationService defaultAuthorizationService;
    private SignatureService signatureService;
    private DigestService digestService;
    private ObjectMapper defaultObjectMapper;
    private RequestBodyCreatorFactory defaultRequestBodyCreatorFactory;
    private Duration defaultConnectTimeout;
    private Executor defaultThreadPool;
    private Clock clock;

    /**
     * Returns a default URI service configured with the specified base URL.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @param baseURL the base URL for the API endpoints
     * @return a configured URIService instance
     * @throws NullPointerException if baseURL is null
     */
    public URIService defaultURIService(String baseURL) {
        requireNonNull(baseURL, "Base URL cannot be null");

        if (isNull(this.defaultURIService)) {
            this.defaultURIService = new URIServiceImpl(baseURL);
        }

        return this.defaultURIService;
    }

    /**
     * Returns a default FI Interface HTTP client configured with the specified services.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @param sslContext       the SSL context for secure connections
     * @param signatureService the service for request signing
     * @param digestService    the service for request digest creation
     * @return a configured FIInterfaceHTTPClient instance
     * @throws NullPointerException if any parameter is null
     */
    public FIInterfaceHTTPClient defaultFIInterfaceHTTPClient(
            SSLContext sslContext,
            SignatureService signatureService,
            DigestService digestService
    ) {
        requireNonNull(sslContext, "SSLContext cannot be null");
        requireNonNull(signatureService, "SignatureService cannot be null");
        requireNonNull(digestService, "DigestService cannot be null");

        if (isNull(this.defaultFIInterfaceHTTPClient)) {
            this.defaultFIInterfaceHTTPClient =
                    FIInterfaceHTTPClient
                            .builder()
                            .withRequestBodyCreatorFactory(
                                    defaultRequestBodyCreatorFactory()
                            )
                            .withConnectTimeout(
                                    defaultConnectTimeout()
                            )
                            .withThreadPool(
                                    defaultThreadPool()
                            )
                            .withObjectMapper(
                                    defaultObjectMapper()
                            )
                            .withSSLContext(sslContext)
                            .withSignatureService(signatureService)
                            .withDigestService(digestService)
                            .build();
        }

        return this.defaultFIInterfaceHTTPClient;

    }

    /**
     * Returns a default authorization service configured for bearer token authentication.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @param clientID     the OAuth client ID
     * @param clientSecret the OAuth client secret
     * @param uriService   the URI service for endpoint resolution
     * @param httpClient   the HTTP client for making requests
     * @return a configured AuthorizationService instance
     * @throws NullPointerException if any parameter is null
     * @throws IOException          if an I/O error occurs during initialization
     * @throws InterruptedException if the operation is interrupted
     * @throws URISyntaxException   if URI syntax is invalid
     */
    public AuthorizationService defaultAuthorizationService(
            String clientID,
            String clientSecret,
            URIService uriService,
            FIInterfaceHTTPClient httpClient
    )
            throws IOException, InterruptedException, URISyntaxException {
        requireNonNull(clientID, "Client ID cannot be null");
        requireNonNull(clientSecret, "Client Secret cannot be null");
        requireNonNull(uriService, "URI Service cannot be null");
        requireNonNull(httpClient, "HTTP Client cannot be null");

        if (isNull(this.defaultAuthorizationService)) {
            this.defaultAuthorizationService =
                    BearerTokenService
                            .builder()
                            .withUriService(uriService)
                            .withFiInterfaceHTTPClient(httpClient)
                            .withClientID(clientID)
                            .withClientSecret(clientSecret)
                            .withScope(
                                    defaultScope()
                            )
                            .build();
        }

        return this.defaultAuthorizationService;
    }

    /**
     * Returns a default request body creator factory with support for JSON and URL-encoded content.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @return a configured RequestBodyCreatorFactory instance
     */
    public RequestBodyCreatorFactory defaultRequestBodyCreatorFactory() {
        if (isNull(this.defaultRequestBodyCreatorFactory)) {
            this.defaultRequestBodyCreatorFactory = new RequestBodyCreatorFactory(
                    List.of(
                            new JSONRequestBodyCreator(
                                    defaultObjectMapper()
                            ),
                            new URLEncodedRequestBodyCreator()
                    )
            );
        }

        return this.defaultRequestBodyCreatorFactory;
    }

    /**
     * Returns a default ObjectMapper configured for JSON processing with Java time support.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @return a configured ObjectMapper instance
     */
    public ObjectMapper defaultObjectMapper() {
        if (isNull(this.defaultObjectMapper)) {
            this.defaultObjectMapper =
                    JsonMapper
                            .builder()
                            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                            .addModule(new JavaTimeModule())
                            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                            .build();
        }

        return this.defaultObjectMapper;
    }

    /**
     * Returns a default digest service for creating message digests.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @return a configured DigestService instance
     */
    public DigestService defaultDigestService() {
        if (isNull(this.digestService)) {
            this.digestService = new DigestServiceImpl();
        }

        return this.digestService;
    }

    /**
     * Returns a default signature service configured with the specified private key and key ID.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @param privateKeyPath the path to the private key file
     * @param keyId          the key identifier for the signature
     * @return a configured SignatureService instance
     * @throws NullPointerException if privateKeyPath or keyId is null
     */
    public SignatureService defaultSignatureService(String privateKeyPath, String keyId) {
        requireNonNull(privateKeyPath, "Private key path cannot be null");
        requireNonNull(keyId, "Key ID cannot be null");

        if (isNull(this.signatureService)) {
            this.signatureService = new SignatureServiceImpl(
                    defaultClock(),
                    privateKeyPath,
                    keyId
            );
        }

        return this.signatureService;
    }

    /**
     * Returns a default clock instance using system UTC time.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @return a Clock instance configured for UTC time
     */
    public Clock defaultClock() {
        if (isNull(this.clock)) {
            this.clock = Clock.systemUTC();
        }

        return this.clock;
    }

    /**
     * Returns the default OAuth scope for the instant payment API.
     *
     * @return the default scope string
     */
    public String defaultScope() {
        return DEFAULT_SCOPE;
    }

    /**
     * Returns the default connection timeout duration.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @return a Duration instance representing the default timeout (30 seconds)
     */
    public Duration defaultConnectTimeout() {
        if (isNull(this.defaultConnectTimeout)) {
            this.defaultConnectTimeout = Duration.ofSeconds(30);
        }

        return this.defaultConnectTimeout;
    }

    /**
     * Returns a default thread pool executor for concurrent operations.
     * Creates a new instance if one doesn't exist yet (singleton pattern).
     *
     * @return an Executor instance with a fixed thread pool of 10 threads
     */
    public Executor defaultThreadPool() {
        if (isNull(this.defaultThreadPool)) {
            this.defaultThreadPool = Executors.newFixedThreadPool(10);
        }

        return this.defaultThreadPool;
    }

}
