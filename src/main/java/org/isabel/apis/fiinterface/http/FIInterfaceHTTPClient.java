package org.isabel.apis.fiinterface.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.isabel.apis.fiinterface.dto.in.BaseBody;
import org.isabel.apis.fiinterface.dto.in.Error;
import org.isabel.apis.fiinterface.dto.in.Response;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.dto.GETJsonRequest;
import org.isabel.apis.fiinterface.http.dto.GETXmlRequest;
import org.isabel.apis.fiinterface.http.dto.HTTPRequest;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreatorFactory;
import org.isabel.apis.fiinterface.http.responsebody.JSONBodyHandler;
import org.isabel.apis.fiinterface.service.integrity.DigestService;
import org.isabel.apis.fiinterface.service.integrity.SignatureService;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandler;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

import static java.util.Objects.requireNonNull;

/**
 * HTTP client for the FI Interface API.
 * <p>
 * Provides functionality to send GET and POST requests to the FI Interface API
 * and handle JSON responses. Supports SSL/TLS configuration, authorization headers,
 * and different media types for request bodies.
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public class FIInterfaceHTTPClient {

    private static final Logger LOGGER = LogManager.getLogger(FIInterfaceHTTPClient.class);

    private static final String ACCEPT_HEADER_NAME = "Accept";
    private static final String CONTENT_TYPE_HEADER_NAME = "Content-Type";
    private static final String IDEMPOTENCY_KEY_HEADER_NAME = "ibanity-idempotency-key";

    private final HttpClient httpClient;
    private final RequestBodyCreatorFactory requestBodyCreatorFactory;
    private final ObjectMapper objectMapper;
    private final SignatureService signatureService;
    private final DigestService digestService;

    private FIInterfaceHTTPClient(
            HttpClient httpClient,
            RequestBodyCreatorFactory requestBodyCreatorFactory,
            ObjectMapper objectMapper,
            SignatureService signatureService,
            DigestService digestService
    ) {
        this.httpClient = httpClient;
        this.requestBodyCreatorFactory = requestBodyCreatorFactory;
        this.objectMapper = objectMapper;
        this.signatureService = signatureService;
        this.digestService = digestService;
    }

    /**
     * Creates a new builder instance for constructing FIInterfaceHTTPClient.
     *
     * @return a new Builder instance
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Sends a GET request for JSON data and returns a typed response.
     * <p>
     * This method is specifically designed for requests that expect JSON responses.
     * The response will be automatically deserialized to the specified type using
     * the configured ObjectMapper.
     * </p>
     *
     * @param <T>        the type of the response body, must extend BaseBody
     * @param getRequest the GET JSON request configuration
     * @return the response containing the deserialized body and status code
     * @throws IOException             if an I/O error occurs during the request
     * @throws InterruptedException    if the request is interrupted
     * @throws FIInterfaceAPIException if the API returns an error response
     */
    public <T extends BaseBody> Response<T> get(GETJsonRequest<T> getRequest)
            throws IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Sending GET JSON request to {}", getRequest.uri());

        HttpRequest request =
                setupBuilder(getRequest)
                        .build();

        return send(
                request,
                getJsonBodyHandler(
                        getRequest.responseType()
                )
        );
    }

    /**
     * Sends a GET request for XML data and returns the response as an InputStream.
     * <p>
     * This method is specifically designed for requests that expect XML responses.
     * The response body is returned as an InputStream for custom XML processing
     * by the caller.
     * </p>
     *
     * @param getRequest the GET XML request configuration
     * @return the response containing the XML input stream and HTTP status code
     * @throws IOException          if an I/O error occurs during the request
     * @throws InterruptedException if the request is interrupted
     */
    public Response<InputStream> get(GETXmlRequest getRequest)
            throws IOException, InterruptedException {
        LOGGER.debug("# Sending GET XML request to {}", getRequest.uri());

        HttpRequest request =
                setupBuilder(getRequest)
                        .build();

        HttpResponse<InputStream> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofInputStream()
        );

        return new Response<>(
                Optional.ofNullable(
                        response.body()
                ),
                response.statusCode()
        );
    }

    /**
     * Sends a POST request with a request body and returns a JSON response.
     *
     * @param <T>         the type of the response body, must extend BaseBody
     * @param postRequest the POST request configuration including body and media type
     * @return the response containing the deserialized body and status code
     * @throws IOException             if an I/O error occurs during the request
     * @throws InterruptedException    if the request is interrupted
     * @throws FIInterfaceAPIException if the API returns an error response
     */
    public <T extends BaseBody> Response<T> post(POSTRequest<T> postRequest)
            throws IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Sending POST request to {}", postRequest.uri());

        HttpRequest request =
                setupPOSTBuilder(postRequest)
                        .build();

        return send(
                request,
                getJsonBodyHandler(
                        postRequest.responseType()
                )
        );
    }

    private HttpRequest.Builder setupBuilder(HTTPRequest<?> httpRequest) {
        HttpRequest.Builder requestBuilder = HttpRequest
                .newBuilder()
                .uri(
                        httpRequest.uri()
                )
                .header(
                        ACCEPT_HEADER_NAME,
                        httpRequest
                                .acceptHeaderValue()
                                .mime()
                )
                .header(
                        IDEMPOTENCY_KEY_HEADER_NAME,
                        httpRequest.idempotencyKey()
                )
                .GET();

        httpRequest
                .authorizationHeader()
                .ifPresent(
                        authorizationHeader -> requestBuilder.header(
                                authorizationHeader.name(),
                                authorizationHeader.value()
                        )
                );

        return requestBuilder;
    }

    private HttpRequest.Builder setupPOSTBuilder(POSTRequest<?> postRequest) {
        HttpRequest.Builder requestBuilder = setupBuilder(postRequest);

        String body = createBody(
                postRequest.requestBody(),
                postRequest.requestBodyMediaType()
        );

        requestBuilder =
                requestBuilder
                        .header(
                                CONTENT_TYPE_HEADER_NAME,
                                postRequest
                                        .requestBodyMediaType()
                                        .mime()
                        )
                        .POST(
                                BodyPublishers.ofString(body)
                        );

        maybeAddSignatureAndDigestHeader(
                requestBuilder,
                postRequest,
                body
        );

        return requestBuilder;
    }

    private void maybeAddSignatureAndDigestHeader(
            HttpRequest.Builder builder,
            POSTRequest<?> postRequest,
            String body
    ) {
        if (postRequest.toSign()) {
            String digest = digestService.createDigest(body);

            signatureService.sign(postRequest, digest);

            builder.header("Digest", digest);
            builder.header(
                    "Signature",
                    postRequest.signature()
            );
        }
    }

    private <T> BodyHandler<T> getJsonBodyHandler(Class<T> responseType) {
        return new JSONBodyHandler<>(responseType, objectMapper);
    }

    private <T extends BaseBody> Response<T> send(
            HttpRequest request,
            BodyHandler<T> bodyHandler
    )
            throws IOException, InterruptedException, FIInterfaceAPIException {
        Response<T> response = mapResponse(
                httpClient.send(request, bodyHandler)
        );

        maybeThrow(response);

        return response;
    }

    private String createBody(Object requestBody, MediaType mediaType) {
        return requestBodyCreatorFactory
                .getRequestBodyCreator(mediaType)
                .createBody(requestBody);
    }

    private <T extends BaseBody> Response<T> mapResponse(HttpResponse<T> httpResponse) {
        return new Response<>(
                Optional.ofNullable(
                        httpResponse.body()
                ),
                httpResponse.statusCode()
        );
    }

    private <T extends BaseBody> void maybeThrow(Response<T> response)
            throws FIInterfaceAPIException {
        List<Error> errors = response
                .body()
                .map(BaseBody::getErrors)
                .orElse(Collections.emptyList());

        if (!errors.isEmpty()) {
            throw new FIInterfaceAPIException(
                    response.statusCode(),
                    errors
            );
        } else if (response.statusCode() >= 400) {
            throw new FIInterfaceAPIException(response.statusCode());
        }
    }

    /**
     * Builder class for constructing FIInterfaceHTTPClient instances.
     * <p>
     * This builder follows the builder pattern and ensures all required
     * dependencies are provided before creating the client instance.
     * </p>
     */
    public static class Builder {
        private Executor executor;
        private Duration connectTimeout;
        private RequestBodyCreatorFactory requestBodyCreatorFactory;
        private ObjectMapper objectMapper;
        private SSLContext sslContext;
        private HttpClient httpClient;
        private SignatureService signatureService;
        private DigestService digestService;

        /**
         * Sets the executor for handling HTTP requests.
         *
         * @param executor the executor to use
         * @return this builder instance
         */
        public Builder withThreadPool(Executor executor) {
            this.executor = executor;
            return this;
        }

        /**
         * Sets the connection timeout duration.
         *
         * @param duration the timeout duration
         * @return this builder instance
         */
        public Builder withConnectTimeout(Duration duration) {
            this.connectTimeout = duration;
            return this;
        }

        /**
         * Sets the request body creator factory.
         *
         * @param factory the factory for creating request bodies
         * @return this builder instance
         */
        public Builder withRequestBodyCreatorFactory(RequestBodyCreatorFactory factory) {
            this.requestBodyCreatorFactory = factory;
            return this;
        }

        /**
         * Sets the Jackson ObjectMapper for JSON processing.
         *
         * @param objectMapper the ObjectMapper to use
         * @return this builder instance
         */
        public Builder withObjectMapper(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
            return this;
        }

        /**
         * Sets the SSL context for secure connections.
         *
         * @param sslContext the SSL context to use
         * @return this builder instance
         */
        public Builder withSSLContext(SSLContext sslContext) {
            this.sslContext = sslContext;
            return this;
        }

        /**
         * Sets a pre-configured HttpClient instance.
         * <p>
         * If this method is used, other configuration methods (like withSSLContext, withConnectTimeout, etc.)
         * will be ignored.
         * </p>
         *
         * @param httpClient the pre-configured HttpClient
         * @return this builder instance
         */
        public Builder withHttpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        /**
         * Sets the signature service for request signing.
         *
         * @param signatureService the signature service to use
         * @return this builder instance
         */
        public Builder withSignatureService(SignatureService signatureService) {
            this.signatureService = signatureService;
            return this;
        }

        /**
         * Sets the digest service for request body hashing.
         *
         * @param digestService the digest service to use
         * @return this builder instance
         */
        public Builder withDigestService(DigestService digestService) {
            this.digestService = digestService;
            return this;
        }

        /**
         * Builds the FIInterfaceHTTPClient instance.
         * <p>
         * All required fields must be set before calling this method.
         * </p>
         *
         * @return a new FIInterfaceHTTPClient instance
         * @throws NullPointerException if any required field is null
         */
        public FIInterfaceHTTPClient build() {
            requireNonNull(requestBodyCreatorFactory, "Request body creator factory must be configured");
            requireNonNull(objectMapper, "ObjectMapper must be configured");
            requireNonNull(signatureService, "Signature service must be configured");
            requireNonNull(digestService, "Digest service must be configured");

            return new FIInterfaceHTTPClient(
                    httpClient(),
                    requestBodyCreatorFactory,
                    objectMapper,
                    signatureService,
                    digestService
            );
        }

        private HttpClient httpClient() {
            return Optional
                    .ofNullable(this.httpClient)
                    .orElseGet(this::defaultHttpClient);
        }

        private HttpClient defaultHttpClient() {
            requireNonNull(executor, "Thread pool must be configured");
            requireNonNull(connectTimeout, "Connect timeout must be configured");
            requireNonNull(sslContext, "SSL context must be configured");

            return HttpClient
                    .newBuilder()
                    .sslContext(sslContext)
                    .connectTimeout(connectTimeout)
                    .executor(executor)
                    .build();
        }
    }

}
