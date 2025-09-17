package org.isabel.apis.fiinterface.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.isabel.apis.fiinterface.dto.in.BaseBody;
import org.isabel.apis.fiinterface.dto.in.Error;
import org.isabel.apis.fiinterface.dto.in.Meta;
import org.isabel.apis.fiinterface.dto.in.Response;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.dto.GETJsonRequest;
import org.isabel.apis.fiinterface.http.dto.GETXmlRequest;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreator;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreatorFactory;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;
import org.isabel.apis.fiinterface.service.integrity.DigestService;
import org.isabel.apis.fiinterface.service.integrity.SignatureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FIInterfaceHTTPClientTest {

    private static final URI TEST_URI = URI.create("https://api.example.com/test");
    private static final String TEST_BODY_STRING = "test request body";
    private static final Duration TEST_TIMEOUT = Duration.ofSeconds(30);

    @Mock
    private HttpClient httpClient;
    @Mock
    private RequestBodyCreatorFactory requestBodyCreatorFactory;
    @Mock
    private RequestBodyCreator requestBodyCreator;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private Executor executor;
    @Mock
    private SSLContext sslContext;
    @Mock
    private HttpResponse<TestResponseBody> httpResponse;
    @Mock
    private HttpResponse<InputStream> httpResponseInputStream;
    @Mock
    private SignatureService signatureService;
    @Mock
    private DigestService digestService;

    private FIInterfaceHTTPClient client;
    private AuthorizationHeader authHeader;
    private TestResponseBody testResponseBody;

    @BeforeEach
    void setUp() {
        authHeader = new AuthorizationHeader("Authorization", "Bearer test-token");
        testResponseBody = new TestResponseBody();

        when(requestBodyCreatorFactory.getRequestBodyCreator(any(MediaType.class)))
                .thenReturn(requestBodyCreator);
        when(requestBodyCreator.createBody(any())).thenReturn(TEST_BODY_STRING);
    }

    static class TestResponseBody implements BaseBody {
        private List<Error> errors;

        @Override
        public List<Error> getErrors() {
            return errors;
        }

        public void setErrors(List<Error> errors) {
            this.errors = errors;
        }
    }

    static class TestRequestBody {
        private String stringField;
        private int intField;

        public TestRequestBody(String stringField, int intField) {
            this.stringField = stringField;
            this.intField = intField;
        }

        public String getStringField() {
            return stringField;
        }

        public int getIntField() {
            return intField;
        }
    }

    @Nested
    @DisplayName("Builder Tests")
    class BuilderTests {

        @Test
        @DisplayName("Should create client with pre-configured HttpClient")
        void shouldCreateClientWithPreConfiguredHttpClient() {
            FIInterfaceHTTPClient client = FIInterfaceHTTPClient
                    .builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSignatureService(signatureService)
                    .withDigestService(digestService)
                    .build();

            assertNotNull(client);
        }

        @Test
        @DisplayName("Should throw NullPointerException when RequestBodyCreatorFactory is missing")
        void shouldThrowNullPointerExceptionWhenRequestBodyCreatorFactoryIsMissing() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient
                    .builder()
                    .withHttpClient(httpClient)
                    .withObjectMapper(objectMapper);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Request body creator factory must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when ObjectMapper is missing")
        void shouldThrowNullPointerExceptionWhenObjectMapperIsMissing() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient
                    .builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("ObjectMapper must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when using default HttpClient with missing executor")
        void shouldThrowNullPointerExceptionWhenUsingDefaultHttpClientWithMissingExecutor() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient
                    .builder()
                    .withConnectTimeout(TEST_TIMEOUT)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSignatureService(signatureService)
                    .withDigestService(digestService)
                    .withSSLContext(sslContext);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Thread pool must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when using default HttpClient with missing timeout")
        void shouldThrowNullPointerExceptionWhenUsingDefaultHttpClientWithMissingTimeout() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient
                    .builder()
                    .withThreadPool(executor)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSignatureService(signatureService)
                    .withDigestService(digestService)
                    .withSSLContext(sslContext);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Connect timeout must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when using default HttpClient with missing SSL context")
        void shouldThrowNullPointerExceptionWhenUsingDefaultHttpClientWithMissingSSLContext() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient
                    .builder()
                    .withThreadPool(executor)
                    .withConnectTimeout(TEST_TIMEOUT)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withSignatureService(signatureService)
                    .withDigestService(digestService)
                    .withObjectMapper(objectMapper);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("SSL context must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should support method chaining in builder pattern")
        void shouldSupportMethodChainingInBuilderPattern() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient.builder();

            assertSame(builder, builder.withHttpClient(httpClient));
            assertSame(builder, builder.withThreadPool(executor));
            assertSame(builder, builder.withConnectTimeout(TEST_TIMEOUT));
            assertSame(builder, builder.withRequestBodyCreatorFactory(requestBodyCreatorFactory));
            assertSame(builder, builder.withObjectMapper(objectMapper));
            assertSame(builder, builder.withSSLContext(sslContext));
            assertSame(builder, builder.withDigestService(digestService));
            assertSame(builder, builder.withSignatureService(signatureService));

            FIInterfaceHTTPClient client = builder.build();
            assertNotNull(client);
        }
    }

    @Nested
    @DisplayName("GET JSON Request Tests")
    class GetJsonRequestTests {

        @BeforeEach
        void setUp()
                throws IOException, InterruptedException {
            client = FIInterfaceHTTPClient
                    .builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSignatureService(signatureService)
                    .withDigestService(digestService)
                    .build();

            when(httpResponse.body()).thenReturn(testResponseBody);
            when(httpResponse.statusCode()).thenReturn(200);
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(httpResponse);
        }

        @Test
        @DisplayName("Should add ibanity-idempotency-key header to GET JSON request")
        void shouldAddIbanityIdempotencyKeyHeaderToGetXmlRequest()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            String idempotencyKey = "json-idempotency-456";

            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey(idempotencyKey)
                    .withResponseType(TestResponseBody.class)
                    .build();

            client.get(getRequest);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> idempotencyHeader = capturedRequest
                    .headers()
                    .firstValue("ibanity-idempotency-key");

            assertTrue(idempotencyHeader.isPresent());
        }

        @Test
        @DisplayName("Should send GET JSON request successfully")
        void shouldSendGetJsonRequestSuccessfully()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withAuthorizationHeader(authHeader)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<TestResponseBody> response = client.get(getRequest);

            assertNotNull(response);
            assertEquals(200, response.statusCode());
            assertTrue(response
                               .body()
                               .isPresent());
            assertEquals(testResponseBody, response
                    .body()
                    .get());

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            assertEquals(TEST_URI, capturedRequest.uri());
            assertEquals("GET", capturedRequest.method());

            Optional<String> acceptHeader = capturedRequest
                    .headers()
                    .firstValue("Accept");
            assertTrue(acceptHeader.isPresent());
            assertEquals("application/vnd.api+json", acceptHeader.get());

            Optional<String> authorizationHeader = capturedRequest
                    .headers()
                    .firstValue("Authorization");
            assertTrue(authorizationHeader.isPresent());
            assertEquals("Bearer test-token", authorizationHeader.get());
        }

        @Test
        @DisplayName("Should send GET JSON request without authorization header")
        void shouldSendGetJsonRequestWithoutAuthorizationHeader()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<TestResponseBody> response = client.get(getRequest);

            assertNotNull(response);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> authorizationHeader = capturedRequest
                    .headers()
                    .firstValue("Authorization");
            assertFalse(authorizationHeader.isPresent());
        }

        @Test
        @DisplayName("Should handle response with null body")
        void shouldHandleResponseWithNullBody()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            when(httpResponse.body()).thenReturn(null);

            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<TestResponseBody> response = client.get(getRequest);

            assertNotNull(response);
            assertEquals(200, response.statusCode());
            assertFalse(response
                                .body()
                                .isPresent());
        }

        @Test
        @DisplayName("Should throw FIInterfaceAPIException when response body contains errors")
        void shouldThrowFIInterfaceAPIExceptionWhenResponseBodyContainsErrors()
                throws IOException, InterruptedException {
            Error error = new Error();
            error.setCode("E001");
            error.setDetail("Test error message");
            error.setMeta(
                    new Meta("test ID")
            );

            TestResponseBody bodyWithErrors = new TestResponseBody();
            bodyWithErrors.setErrors(List.of(error));

            when(httpResponse.body()).thenReturn(bodyWithErrors);

            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withIdempotencyKey("test-id")
                    .build();

            FIInterfaceAPIException exception = assertThrows(FIInterfaceAPIException.class,
                                                             () -> client.get(getRequest));

            assertEquals(1, exception
                    .getErrors()
                    .size());
            assertEquals("E001", exception
                    .getErrors()
                    .stream()
                    .findFirst()
                    .get()
                    .code());
            assertEquals("Test error message", exception
                    .getErrors()
                    .stream()
                    .findFirst()
                    .get()
                    .detail()
            );
        }

        @Test
        @DisplayName("Should propagate IOException from HttpClient")
        void shouldPropagateIOExceptionFromHttpClient()
                throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new IOException("Network error"));

            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withIdempotencyKey("test-id")
                    .build();

            assertThrows(IOException.class, () -> client.get(getRequest));
        }

        @Test
        @DisplayName("Should propagate InterruptedException from HttpClient")
        void shouldPropagateInterruptedExceptionFromHttpClient()
                throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new InterruptedException("Request interrupted"));

            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withIdempotencyKey("test-id")
                    .build();

            assertThrows(InterruptedException.class, () -> client.get(getRequest));
        }

        @Test
        @DisplayName("Should throw FIInterfaceAPIException when status code is 400 or higher with empty body")
        void shouldThrowFIInterfaceAPIExceptionWhenStatusCodeIs400OrHigherWithEmptyBody()
                throws IOException, InterruptedException {
            when(httpResponse.body()).thenReturn(null);
            when(httpResponse.statusCode()).thenReturn(404);

            GETJsonRequest<TestResponseBody> getRequest = GETJsonRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withIdempotencyKey("test-id")
                    .build();

            FIInterfaceAPIException exception = assertThrows(FIInterfaceAPIException.class,
                                                             () -> client.get(getRequest));

            assertTrue(exception
                               .getErrors()
                               .isEmpty());
        }
    }

    @Nested
    @DisplayName("GET XML Request Tests")
    class GetXmlRequestTests {

        private InputStream mockInputStream;

        @BeforeEach
        void setUp()
                throws IOException, InterruptedException {
            client = FIInterfaceHTTPClient
                    .builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSignatureService(signatureService)
                    .withDigestService(digestService)
                    .build();

            mockInputStream = new java.io.ByteArrayInputStream("<?xml version=\"1.0\"?><root>test</root>".getBytes());

            when(httpResponseInputStream.body()).thenReturn(mockInputStream);
            when(httpResponseInputStream.statusCode()).thenReturn(200);
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(httpResponseInputStream);
        }

        @Test
        @DisplayName("Should add ibanity-idempotency-key header to GET XML request")
        void shouldAddIbanityIdempotencyKeyHeaderToGetXmlRequest()
                throws IOException, InterruptedException {
            String idempotencyKey = "xml-idempotency-456";

            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey(idempotencyKey)
                    .build();

            client.get(getRequest);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> idempotencyHeader = capturedRequest
                    .headers()
                    .firstValue("ibanity-idempotency-key");

            assertTrue(idempotencyHeader.isPresent());
        }

        @Test
        @DisplayName("Should send GET XML request successfully")
        void shouldSendGetXmlRequestSuccessfully()
                throws IOException, InterruptedException {
            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withAuthorizationHeader(authHeader)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<InputStream> response = client.get(getRequest);

            assertNotNull(response);
            assertEquals(200, response.statusCode());
            assertTrue(response
                               .body()
                               .isPresent());
            assertEquals(mockInputStream, response
                    .body()
                    .get());

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            assertEquals(TEST_URI, capturedRequest.uri());
            assertEquals("GET", capturedRequest.method());

            Optional<String> acceptHeader = capturedRequest
                    .headers()
                    .firstValue("Accept");
            assertTrue(acceptHeader.isPresent());
            assertEquals("*/*", acceptHeader.get());

            Optional<String> authorizationHeader = capturedRequest
                    .headers()
                    .firstValue("Authorization");
            assertTrue(authorizationHeader.isPresent());
            assertEquals("Bearer test-token", authorizationHeader.get());
        }

        @Test
        @DisplayName("Should send GET XML request without authorization header")
        void shouldSendGetXmlRequestWithoutAuthorizationHeader()
                throws IOException, InterruptedException {
            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<InputStream> response = client.get(getRequest);

            assertNotNull(response);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> authorizationHeader = capturedRequest
                    .headers()
                    .firstValue("Authorization");
            assertFalse(authorizationHeader.isPresent());
        }

        @Test
        @DisplayName("Should handle XML response with null body")
        void shouldHandleXmlResponseWithNullBody()
                throws IOException, InterruptedException {
            when(httpResponseInputStream.body()).thenReturn(null);

            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<InputStream> response = client.get(getRequest);

            assertNotNull(response);
            assertEquals(200, response.statusCode());
            assertFalse(response
                                .body()
                                .isPresent());
        }

        @Test
        @DisplayName("Should handle XML response with error status code")
        void shouldHandleXmlResponseWithErrorStatusCode()
                throws IOException, InterruptedException {
            when(httpResponseInputStream.statusCode()).thenReturn(404);

            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<InputStream> response = client.get(getRequest);

            assertNotNull(response);
            assertEquals(404, response.statusCode());
            assertTrue(response
                               .body()
                               .isPresent());
            assertEquals(mockInputStream, response
                    .body()
                    .get());
        }

        @Test
        @DisplayName("Should propagate IOException from HttpClient for XML request")
        void shouldPropagateIOExceptionFromHttpClientForXmlRequest()
                throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new IOException("Network error"));

            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey("test-id")
                    .build();

            assertThrows(IOException.class, () -> client.get(getRequest));
        }

        @Test
        @DisplayName("Should propagate InterruptedException from HttpClient for XML request")
        void shouldPropagateInterruptedExceptionFromHttpClientForXmlRequest()
                throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new InterruptedException("Request interrupted"));

            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey("test-id")
                    .build();

            assertThrows(InterruptedException.class, () -> client.get(getRequest));
        }

        @Test
        @DisplayName("Should use correct Accept header for XML requests")
        void shouldUseCorrectAcceptHeaderForXmlRequests()
                throws IOException, InterruptedException {
            GETXmlRequest getRequest = GETXmlRequest
                    .builder()
                    .withUri(TEST_URI)
                    .withIdempotencyKey("test-id")
                    .build();

            client.get(getRequest);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> acceptHeader = capturedRequest
                    .headers()
                    .firstValue("Accept");
            assertTrue(acceptHeader.isPresent());
            assertEquals("*/*", acceptHeader.get());
        }
    }

    @Nested
    @DisplayName("POST Request Tests")
    class PostRequestTests {

        @BeforeEach
        void setUp()
                throws IOException, InterruptedException {
            client = FIInterfaceHTTPClient
                    .builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSignatureService(signatureService)
                    .withDigestService(digestService)
                    .build();

            when(httpResponse.body()).thenReturn(testResponseBody);
            when(httpResponse.statusCode()).thenReturn(201);
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(httpResponse);
        }

        @Test
        @DisplayName("Should send POST request successfully")
        void shouldSendPostRequestSuccessfully()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            TestRequestBody requestBody = new TestRequestBody("test", 42);

            POSTRequest<TestResponseBody> postRequest = POSTRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAuthorizationHeader(authHeader)
                    .withAcceptHeaderValue(MediaType.JSON)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<TestResponseBody> response = client.post(postRequest);

            assertNotNull(response);
            assertEquals(201, response.statusCode());
            assertTrue(response
                               .body()
                               .isPresent());
            assertEquals(testResponseBody, response
                    .body()
                    .get());

            verify(requestBodyCreatorFactory).getRequestBodyCreator(MediaType.URL_ENCODED);
            verify(requestBodyCreator).createBody(requestBody);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            assertEquals(TEST_URI, capturedRequest.uri());
            assertEquals("POST", capturedRequest.method());

            Optional<String> acceptHeader = capturedRequest
                    .headers()
                    .firstValue("Accept");
            assertTrue(acceptHeader.isPresent());
            assertEquals("application/json", acceptHeader.get());

            Optional<String> contentTypeHeader = capturedRequest
                    .headers()
                    .firstValue("Content-Type");
            assertTrue(contentTypeHeader.isPresent());
            assertEquals("application/x-www-form-urlencoded", contentTypeHeader.get());

            Optional<String> authorizationHeader = capturedRequest
                    .headers()
                    .firstValue("Authorization");
            assertTrue(authorizationHeader.isPresent());
            assertEquals("Bearer test-token", authorizationHeader.get());
        }

        @Test
        @DisplayName("Should send POST request without authorization header")
        void shouldSendPostRequestWithoutAuthorizationHeader()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            TestRequestBody requestBody = new TestRequestBody("test", 42);

            POSTRequest<TestResponseBody> postRequest = POSTRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAcceptHeaderValue(MediaType.JSON)
                    .withIdempotencyKey("test-id")
                    .build();

            Response<TestResponseBody> response = client.post(postRequest);

            assertNotNull(response);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> authorizationHeader = capturedRequest
                    .headers()
                    .firstValue("Authorization");
            assertFalse(authorizationHeader.isPresent());
        }

        @Test
        @DisplayName("Should throw FIInterfaceAPIException when POST response contains errors")
        void shouldThrowFIInterfaceAPIExceptionWhenPostResponseContainsErrors()
                throws IOException, InterruptedException {
            Error error = new Error();
            error.setCode("E002");
            error.setDetail("Validation error");
            error.setMeta(
                    new Meta("test ID")
            );

            TestResponseBody bodyWithErrors = new TestResponseBody();
            bodyWithErrors.setErrors(List.of(error));

            when(httpResponse.body()).thenReturn(bodyWithErrors);

            TestRequestBody requestBody = new TestRequestBody("test", 42);
            POSTRequest<TestResponseBody> postRequest = POSTRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAcceptHeaderValue(MediaType.JSON)
                    .withIdempotencyKey("test-id")
                    .build();

            FIInterfaceAPIException exception = assertThrows(FIInterfaceAPIException.class,
                                                             () -> client.post(postRequest));

            assertEquals(1, exception
                    .getErrors()
                    .size());
            assertEquals("E002", exception
                    .getErrors()
                    .stream()
                    .findFirst()
                    .get()
                    .code());
            assertEquals("Validation error", exception
                    .getErrors()
                    .stream()
                    .findFirst()
                    .get()
                    .detail());
        }


        @Test
        @DisplayName("Should propagate IOException from HttpClient for POST request")
        void shouldPropagateIOExceptionFromHttpClientForPostRequest()
                throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new IOException("Network error"));

            TestRequestBody requestBody = new TestRequestBody("test", 42);
            POSTRequest<TestResponseBody> postRequest = POSTRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAcceptHeaderValue(MediaType.JSON)
                    .withIdempotencyKey("test-id")
                    .build();

            assertThrows(IOException.class, () -> client.post(postRequest));
        }

        @Test
        @DisplayName("Should propagate InterruptedException from HttpClient for POST request")
        void shouldPropagateInterruptedExceptionFromHttpClientForPostRequest()
                throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new InterruptedException("Request interrupted"));

            TestRequestBody requestBody = new TestRequestBody("test", 42);
            POSTRequest<TestResponseBody> postRequest = POSTRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAcceptHeaderValue(MediaType.JSON)
                    .withIdempotencyKey("test-id")
                    .build();

            assertThrows(InterruptedException.class, () -> client.post(postRequest));
        }

        @Test
        @DisplayName("Should throw FIInterfaceAPIException when status code is 400 or higher with empty body")
        void shouldThrowFIInterfaceAPIExceptionWhenStatusCodeIs400OrHigherWithEmptyBody()
                throws IOException, InterruptedException {
            when(httpResponse.body()).thenReturn(null);
            when(httpResponse.statusCode()).thenReturn(400);

            TestRequestBody requestBody = new TestRequestBody("test", 42);
            POSTRequest<TestResponseBody> postRequest = POSTRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAcceptHeaderValue(MediaType.JSON)
                    .withIdempotencyKey("test-id")
                    .build();

            FIInterfaceAPIException exception = assertThrows(FIInterfaceAPIException.class,
                                                             () -> client.post(postRequest));

            assertTrue(exception
                               .getErrors()
                               .isEmpty());
        }

        @Test
        @DisplayName("Should add ibanity-idempotency-key header to POST request")
        void shouldAddIbanityIdempotencyKeyHeaderToPostRequest()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            String idempotencyKey = "post-idempotency-789";
            TestRequestBody requestBody = new TestRequestBody("test", 42);

            POSTRequest<TestResponseBody> postRequest = POSTRequest
                    .<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAcceptHeaderValue(MediaType.JSON)
                    .withIdempotencyKey(idempotencyKey)
                    .build();

            client.post(postRequest);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> idempotencyHeader = capturedRequest
                    .headers()
                    .firstValue("ibanity-idempotency-key");

            assertTrue(idempotencyHeader.isPresent());
            assertEquals(idempotencyKey, idempotencyHeader.get());
        }
    }
}
