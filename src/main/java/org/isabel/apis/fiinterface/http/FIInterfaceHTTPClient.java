package org.isabel.apis.fiinterface.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.isabel.apis.fiinterface.dto.in.BaseBody;
import org.isabel.apis.fiinterface.dto.in.Error;
import org.isabel.apis.fiinterface.dto.in.File;
import org.isabel.apis.fiinterface.dto.in.Response;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.dto.GETRequest;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.http.requestbody.MediaType;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreatorFactory;
import org.isabel.apis.fiinterface.http.responsebody.JSONBodyHandler;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandler;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

import static java.util.Objects.*;

/**
 * HTTP client for the FI Interface API.
 * <p>
 * This client provides functionality to send GET and POST requests to the FI Interface API,
 * handle JSON responses, and download binary files. It supports SSL/TLS configuration,
 * authorization headers, and different media types for request bodies.
 * </p>
 * <p>
 * The client is built using the Java 11+ HttpClient and requires proper SSL context
 * configuration for secure communication with the API endpoints.
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public class FIInterfaceHTTPClient {

    private static final Logger LOGGER = LogManager.getLogger(FIInterfaceHTTPClient.class);

    private static final String ACCEPT_HEADER_NAME = "Accept";
    private static final String ACCEPT_HEADER_JSON_VALUE = "application/json";
    private static final String ACCEPT_HEADER_BINARY_VALUE = "application/octet-stream";

    private static final String CONTENT_TYPE_HEADER_NAME = "Content-Type";

    private static final String CONTENT_DISPOSITION_HEADER = "Content-Disposition";
    private static final String DEFAULT_FILE_NAME = "downloaded_file";

    private final HttpClient httpClient;
    private final RequestBodyCreatorFactory requestBodyCreatorFactory;
    private final ObjectMapper objectMapper;

    private FIInterfaceHTTPClient(
            HttpClient httpClient,
            RequestBodyCreatorFactory requestBodyCreatorFactory,
            ObjectMapper objectMapper
    ) {
        this.httpClient = httpClient;
        this.requestBodyCreatorFactory = requestBodyCreatorFactory;
        this.objectMapper = objectMapper;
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
     * Sends a GET request and returns a JSON response.
     *
     * @param <T>        the type of the response body, must extend BaseBody
     * @param getRequest the GET request configuration
     * @return the response containing the deserialized body and status code
     * @throws IOException              if an I/O error occurs during the request
     * @throws InterruptedException     if the request is interrupted
     * @throws FIInterfaceAPIException  if the API returns an error response
     */
    public <T extends BaseBody> Response<T> get(GETRequest<T> getRequest)
            throws IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Sending GET request to {}", getRequest.uri());

        HttpRequest request =
                setupBuilder(
                        getRequest.uri(),
                        getRequest.authorizationHeader(),
                        ACCEPT_HEADER_JSON_VALUE
                )
                        .build();

        return send(
                request,
                getJsonBodyHandler(
                        getRequest.responseType()
                )
        );
    }

    /**
     * Sends a POST request with a request body and returns a JSON response.
     *
     * @param <T>         the type of the response body, must extend BaseBody
     * @param postRequest the POST request configuration including body and media type
     * @return the response containing the deserialized body and status code
     * @throws IOException              if an I/O error occurs during the request
     * @throws InterruptedException     if the request is interrupted
     * @throws FIInterfaceAPIException  if the API returns an error response
     */
    public <T extends BaseBody> Response<T> post(POSTRequest<T> postRequest)
            throws IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Sending POST request to {}", postRequest.uri());

        HttpRequest request =
                setupBuilder(
                        postRequest.uri(),
                        postRequest.authorizationHeader(),
                        ACCEPT_HEADER_JSON_VALUE,
                        postRequest.requestBody(),
                        postRequest.requestBodyMediaType()
                )
                        .build();

        return send(
                request,
                getJsonBodyHandler(
                        postRequest.responseType()
                )
        );
    }

    /**
     * Downloads a file from the API as a binary stream.
     *
     * @param getRequest the GET request configuration for file download
     * @return the response containing the file data and status code
     * @throws IOException          if an I/O error occurs during the request
     * @throws InterruptedException if the request is interrupted
     */
    public Response<File> download(GETRequest<File> getRequest)
            throws IOException, InterruptedException {
        LOGGER.debug("# Retrieving file from {}", getRequest.uri());

        HttpResponse<InputStream> response = httpClient.send(
                setupBuilder(
                        getRequest.uri(),
                        getRequest.authorizationHeader(),
                        ACCEPT_HEADER_BINARY_VALUE
                )
                        .build(),
                HttpResponse.BodyHandlers.ofInputStream()
        );

        return createFile(response);
    }

    private HttpRequest.Builder setupBuilder(
            URI uri,
            AuthorizationHeader authorizationHeader,
            String acceptHeaderValue
    ) {
        HttpRequest.Builder requestBuilder = HttpRequest
                .newBuilder()
                .uri(uri)
                .header(ACCEPT_HEADER_NAME, acceptHeaderValue)
                .GET();

        maybeAddAuthorizationHeader(
                requestBuilder,
                authorizationHeader
        );

        return requestBuilder;
    }

    private HttpRequest.Builder setupBuilder(
            URI uri,
            AuthorizationHeader authorizationHeader,
            String acceptHeaderValue,
            Object requestBody,
            MediaType requestBodyMediaType
    ) {
        HttpRequest.Builder requestBuilder = setupBuilder(
                uri, authorizationHeader, acceptHeaderValue
        );

        String body = createBody(requestBody, requestBodyMediaType);

        requestBuilder =
                requestBuilder
                        .header(
                                CONTENT_TYPE_HEADER_NAME,
                                requestBodyMediaType.getContentTypeHeaderValue()
                        )
                        .POST(
                                BodyPublishers.ofString(body)
                        );

        return requestBuilder;
    }

    private Response<File> createFile(HttpResponse<InputStream> response) {
        String fileName =
                getFileNameFromContentDispositionHeader(
                        response
                                .headers()
                                .firstValue(CONTENT_DISPOSITION_HEADER)
                                .orElse("")
                );

        File file = new File(
                fileName,
                response.body()
        );

        return new Response<>(
                file,
                response.statusCode()
        );
    }

    private String getFileNameFromContentDispositionHeader(String contentDispositionHeader) {
        if (contentDispositionHeader.isBlank()) {
            return DEFAULT_FILE_NAME;
        } else {
            String[] parts = contentDispositionHeader.split("filename=");

            return parts.length > 1 ?
                    parts[1] :
                    DEFAULT_FILE_NAME;
        }
    }

    private void maybeAddAuthorizationHeader(
            HttpRequest.Builder requestBuilder,
            AuthorizationHeader authorizationHeader
    ) {
        Optional
                .ofNullable(authorizationHeader)
                .ifPresent(header -> requestBuilder.header(header.name(), header.value()));
    }

    private <T> BodyHandler<T> getJsonBodyHandler(Class<T> responseType) {
        return new JSONBodyHandler<>(responseType, objectMapper);
    }

    private <T extends BaseBody> Response<T> send(
            HttpRequest request,
            BodyHandler<T> bodyHandler
    )
            throws IOException, InterruptedException, FIInterfaceAPIException {
        HttpResponse<T> response = httpClient.send(request, bodyHandler);

        T body = maybeThrow(
                response.body()
        );

        return new Response<>(
                Optional.ofNullable(body),
                response.statusCode()
        );
    }

    private String createBody(Object requestBody, MediaType mediaType) {
        return requestBodyCreatorFactory
                .getRequestBodyCreator(mediaType)
                .createBody(requestBody);
    }

    private SSLParameters sslParameters() {
        SSLParameters sslParam = new SSLParameters();

        sslParam.setNeedClientAuth(true);

        return sslParam;
    }

    private <T extends BaseBody> T maybeThrow(T body)
            throws FIInterfaceAPIException {
        return isNull(body) ?
                null :
                throwIfBodyHasErrors(body);
    }

    private <T extends BaseBody> T throwIfBodyHasErrors(T body)
            throws FIInterfaceAPIException {
        List<Error> errors = body.getErrors();

        if (nonNull(errors) && !errors.isEmpty()) {
            throw new FIInterfaceAPIException(
                    body.getErrors()
            );
        } else {
            return body;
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

            return new FIInterfaceHTTPClient(
                    httpClient(),
                    requestBodyCreatorFactory,
                    objectMapper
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
