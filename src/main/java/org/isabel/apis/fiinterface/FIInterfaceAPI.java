package org.isabel.apis.fiinterface;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.isabel.apis.fiinterface.dto.in.*;
import org.isabel.apis.fiinterface.dto.out.CreatePaymentStatusReportRequestBody;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.MediaType;
import org.isabel.apis.fiinterface.http.dto.GETJsonRequest;
import org.isabel.apis.fiinterface.http.dto.GETXmlRequest;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService;
import org.isabel.apis.fiinterface.service.integrity.DigestService;
import org.isabel.apis.fiinterface.service.integrity.SignatureService;
import org.isabel.apis.fiinterface.service.uri.URIService;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.util.Optional;
import java.util.UUID;

/**
 * Main API client for the FI (Financial Institution) Interface.
 * <p>
 * This class provides a high-level interface for interacting with the FI Interface API.
 * It encapsulates HTTP communication, authorization management, and URI construction
 * to provide simple method calls for accessing various API endpoints.
 * </p>
 * <p>
 * The API supports operations for retrieving VOP (Verification of Payee) data,
 * digital signatures, JWKS (JSON Web Key Set), and banking files. All operations
 * require proper authentication which is handled automatically by the authorization service.
 * </p>
 * <p>
 * Example usage:
 * <pre>
 * FIInterfaceAPI api = FIInterfaceAPI.builder()
 *     .withBaseUrl("https://api.example.com")
 *     .withClientID("your-client-id")
 *     .withClientSecret("your-client-secret")
 *     .withSignatureKeyId("your-signature-key-id")
 *     .withSignaturePrivateKeyPath("/path/to/your/private/key.pem")
 *     .withSSLContext(sslContext)
 *     .build();
 *
 * Response&lt;Vops&gt; vops = api.getVops("banking-file-id");
 * </pre>
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public class FIInterfaceAPI {

    private static final Logger LOGGER = LogManager.getLogger(FIInterfaceAPI.class);

    private final URIService uriService;
    private final FIInterfaceHTTPClient httpClient;
    private final AuthorizationService authorizationService;

    private FIInterfaceAPI(
            URIService uriService,
            FIInterfaceHTTPClient httpClient,
            AuthorizationService authorizationService
    )
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
        this.uriService = uriService;
        this.httpClient = httpClient;
        this.authorizationService = authorizationService;

        LOGGER.info("# Initializing authorization service.");

        authorizationService.refresh();
    }

    /**
     * Creates a new builder instance for constructing FIInterfaceAPI.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {return new Builder();}

    /**
     * Retrieves VOP (Verification of Payee) data for a specific banking file.
     *
     * @param bankingFileID the unique identifier of the banking file
     * @return response containing VOP data and HTTP status code
     * @throws URISyntaxException      if URI construction fails
     * @throws IOException             if an I/O error occurs during the request
     * @throws InterruptedException    if the request is interrupted
     * @throws FIInterfaceAPIException if the API returns an error response
     */
    public Response<Vops> getVops(String bankingFileID)
            throws URISyntaxException, IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Fetching vop with ID {}", bankingFileID);

        GETJsonRequest<Vops> request = GETJsonRequest
                .<Vops>builder()
                .withUri(
                        uriService.getVopURI(bankingFileID)
                )
                .withResponseType(Vops.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .withIdempotencyKey(
                        UUID
                                .randomUUID()
                                .toString()
                )
                .build();

        return httpClient.get(request);
    }

    /**
     * Retrieves digital signatures for a specific banking file.
     *
     * @param bankingFileID the unique identifier of the banking file
     * @return response containing signature data and HTTP status code
     * @throws URISyntaxException      if URI construction fails
     * @throws IOException             if an I/O error occurs during the request
     * @throws InterruptedException    if the request is interrupted
     * @throws FIInterfaceAPIException if the API returns an error response
     */
    public Response<Signatures> getSignatures(String bankingFileID)
            throws URISyntaxException, IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Fetching signatures with ID {}", bankingFileID);

        GETJsonRequest<Signatures> request = GETJsonRequest
                .<Signatures>builder()
                .withUri(
                        uriService.getSignaturesURI(bankingFileID)
                )
                .withResponseType(Signatures.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .withIdempotencyKey(
                        UUID
                                .randomUUID()
                                .toString()
                )
                .build();

        return httpClient.get(request);
    }

    /**
     * Retrieves the raw banking file as an InputStream for a specific banking file ID.
     *
     * @param bankingFileID the unique identifier of the banking file
     * @return response containing InputStream of the banking file and HTTP status code
     * @throws URISyntaxException      if URI construction fails
     * @throws IOException             if an I/O error occurs during the request
     * @throws InterruptedException    if the request is interrupted
     * @throws FIInterfaceAPIException if the API returns an error response
     */
    public Response<InputStream> getBankingFile(String bankingFileID)
            throws URISyntaxException, FIInterfaceAPIException, IOException, InterruptedException {
        LOGGER.debug("# Fetching banking file with ID {}", bankingFileID);

        GETXmlRequest request = GETXmlRequest
                .builder()
                .withUri(
                        uriService.getBankingFileURI(bankingFileID)
                )
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .withIdempotencyKey(
                        UUID
                                .randomUUID()
                                .toString()
                )
                .build();

        return httpClient.get(request);
    }

    /**
     * Creates a payment status report for a specific banking file.
     *
     * @param bankingFileID the unique identifier of the banking file
     * @param body          the request body containing payment status report details
     * @return response indicating success or failure of the operation
     * @throws URISyntaxException      if URI construction fails
     * @throws IOException             if an I/O error occurs during the request
     * @throws InterruptedException    if the request is interrupted
     * @throws FIInterfaceAPIException if the API returns an error response
     */
    public Response<Empty> createPaymentStatusReport(String bankingFileID, CreatePaymentStatusReportRequestBody body)
            throws URISyntaxException, FIInterfaceAPIException, IOException, InterruptedException {
        LOGGER.debug("# Creating payment status report for banking file ID {}", bankingFileID);

        POSTRequest<Empty> request = POSTRequest
                .<Empty>builder()
                .withUri(
                        uriService.createPaymentStatusReportURI(bankingFileID)
                )
                .withRequestBody(body)
                .withRequestBodyMediaType(MediaType.JSON_API)
                .withResponseType(Empty.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .withAcceptHeaderValue(MediaType.JSON_API)
                .withIdempotencyKey(
                        UUID
                                .randomUUID()
                                .toString()
                )
                .toSign(true)
                .build();

        return httpClient.post(request);
    }

    /**
     * Retrieves the JSON Web Key Set (JWKS) from the API.
     *
     * @return response containing JWKS data and HTTP status code
     * @throws URISyntaxException      if URI construction fails
     * @throws IOException             if an I/O error occurs during the request
     * @throws InterruptedException    if the request is interrupted
     * @throws FIInterfaceAPIException if the API returns an error response
     */
    public Response<Jwks> getJwks()
            throws URISyntaxException, IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Fetching JWKS");

        GETJsonRequest<Jwks> request = GETJsonRequest
                .<Jwks>builder()
                .withUri(
                        uriService.getJwksURI()
                )
                .withResponseType(Jwks.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .withIdempotencyKey(
                        UUID
                                .randomUUID()
                                .toString()
                )
                .build();

        return httpClient.get(request);
    }

    /**
     * Builder class for constructing FIInterfaceAPI instances.
     * <p>
     * Required parameters:
     * <ul>
     *   <li>Base URL - The root URL of the API endpoints</li>
     *   <li>Client ID - OAuth 2.0 client identifier</li>
     *   <li>Client Secret - OAuth 2.0 client secret</li>
     *   <li>SSL Context - SSL context for secure connections</li>
     * </ul>
     * </p>
     * <p>
     * Optional parameters (defaults will be created if not provided):
     * <ul>
     *   <li>Authorization Service - For custom authentication implementations</li>
     *   <li>URI Service - For custom URI construction logic</li>
     *   <li>HTTP Client - For custom HTTP client configurations</li>
     * </ul>
     * </p>
     */
    public static class Builder {
        private final APIDefaults apiDefaults;

        private String baseUrl;
        private String clientID;
        private String clientSecret;
        private String signatureKeyId;
        private String signaturePrivateKeyPath;

        private AuthorizationService authorizationService;
        private URIService uriService;
        private FIInterfaceHTTPClient httpClient;
        private SignatureService signatureService;
        private DigestService digestService;
        private SSLContext sslContext;

        /**
         * Creates a new builder instance with default API configurations.
         */
        public Builder() {
            this.apiDefaults = new APIDefaults();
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
         * Sets the base URL for the API endpoints.
         *
         * @param baseUrl the base URL (e.g., "https://api.example.com")
         * @return this builder instance
         */
        public Builder withBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the key ID for signing requests.
         *
         * @param signatureKeyId the key ID
         * @return this builder instance
         */
        public Builder withSignatureKeyId(String signatureKeyId) {
            this.signatureKeyId = signatureKeyId;
            return this;
        }

        /**
         * Sets the path to the private key file used for signing requests.
         *
         * @param signaturePrivateKeyPath the file path to the private key
         * @return this builder instance
         */
        public Builder withSignaturePrivateKeyPath(String signaturePrivateKeyPath) {
            this.signaturePrivateKeyPath = signaturePrivateKeyPath;
            return this;
        }

        /**
         * Sets a custom authorization service implementation.
         * <p>
         * If not provided, a default BearerTokenService will be created using
         * the provided client credentials.
         * </p>
         *
         * @param authorizationService the authorization service to use
         * @return this builder instance
         */
        public Builder withAuthorizationService(AuthorizationService authorizationService) {
            this.authorizationService = authorizationService;
            return this;
        }

        /**
         * Sets a custom URI service implementation.
         * <p>
         * If not provided, a default URIServiceImpl will be created using
         * the provided base URL.
         * </p>
         *
         * @param uriService the URI service to use
         * @return this builder instance
         */
        public Builder withUriService(URIService uriService) {
            this.uriService = uriService;
            return this;
        }

        /**
         * Sets a custom HTTP client implementation.
         * <p>
         * If not provided, a default FIInterfaceHTTPClient will be created using
         * the provided SSL context and default configurations.
         * </p>
         *
         * @param httpClient the HTTP client to use
         * @return this builder instance
         */
        public Builder withHttpClient(FIInterfaceHTTPClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        /**
         * Sets a custom signature service implementation.
         * <p>
         * If not provided, a default SignatureService will be created using
         * the provided key ID and private key path.
         * </p>
         *
         * @param signatureService the signature service to use
         * @return this builder instance
         */
        public Builder withSignatureService(SignatureService signatureService) {
            this.signatureService = signatureService;
            return this;
        }

        /**
         * Sets a custom digest service implementation.
         * <p>
         * If not provided, a default DigestService will be created.
         * </p>
         *
         * @param digestService the digest service to use
         * @return this builder instance
         */
        public Builder withDigestService(DigestService digestService) {
            this.digestService = digestService;
            return this;
        }

        /**
         * Sets the SSL context for secure HTTPS connections.
         * <p>
         * This is required for mutual TLS authentication with the API.
         * The SSL context should be configured with the appropriate client
         * certificates and trust stores.
         * </p>
         *
         * @param sslContext the SSL context to use
         * @return this builder instance
         */
        public Builder withSSLContext(SSLContext sslContext) {
            this.sslContext = sslContext;
            return this;
        }

        /**
         * Builds the FIInterfaceAPI instance.
         * <p>
         * All required fields must be set before calling this method.
         * Missing optional dependencies will be created using default implementations.
         * </p>
         *
         * @return a new FIInterfaceAPI instance
         * @throws IOException             if an I/O error occurs during initialization
         * @throws InterruptedException    if the initialization is interrupted
         * @throws URISyntaxException      if URI construction fails during initialization
         * @throws FIInterfaceAPIException if API initialization fails
         * @throws NullPointerException    if any required field is null
         */
        public FIInterfaceAPI build()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            return new FIInterfaceAPI(
                    uriService(),
                    httpClient(),
                    authorizationService()
            );
        }

        private URIService uriService() {
            return Optional
                    .ofNullable(uriService)
                    .orElse(
                            apiDefaults.defaultURIService(baseUrl)
                    );
        }

        private FIInterfaceHTTPClient httpClient() {
            return Optional
                    .ofNullable(httpClient)
                    .orElse(
                            apiDefaults.defaultFIInterfaceHTTPClient(
                                    sslContext,
                                    signatureService(),
                                    digestService()
                            )
                    );
        }

        private AuthorizationService authorizationService()
                throws IOException, InterruptedException, URISyntaxException {
            return Optional
                    .ofNullable(authorizationService)
                    .orElse(
                            apiDefaults.defaultAuthorizationService(
                                    clientID,
                                    clientSecret,
                                    uriService(),
                                    httpClient()
                            )
                    );
        }

        private SignatureService signatureService() {
            return Optional
                    .ofNullable(signatureService)
                    .orElse(
                            apiDefaults.defaultSignatureService(
                                    signaturePrivateKeyPath,
                                    signatureKeyId
                            )
                    );
        }

        private DigestService digestService() {
            return Optional
                    .ofNullable(digestService)
                    .orElse(
                            apiDefaults.defaultDigestService()
                    );
        }
    }

}
