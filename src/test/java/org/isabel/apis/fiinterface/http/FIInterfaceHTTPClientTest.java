package org.isabel.apis.fiinterface.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.isabel.apis.fiinterface.dto.in.*;
import org.isabel.apis.fiinterface.dto.in.Error;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.dto.GETRequest;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.http.requestbody.MediaType;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreator;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreatorFactory;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;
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
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FIInterfaceHTTPClientTest {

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

    private static final URI TEST_URI = URI.create("https://api.example.com/test");
    private static final String TEST_BODY_STRING = "test request body";
    private static final Duration TEST_TIMEOUT = Duration.ofSeconds(30);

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

    @Nested
    @DisplayName("Builder Tests")
    class BuilderTests {

        @Test
        @DisplayName("Should create client with pre-configured HttpClient")
        void shouldCreateClientWithPreConfiguredHttpClient() {
            FIInterfaceHTTPClient client = FIInterfaceHTTPClient.builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .build();

            assertNotNull(client);
        }

        @Test
        @DisplayName("Should throw NullPointerException when RequestBodyCreatorFactory is missing")
        void shouldThrowNullPointerExceptionWhenRequestBodyCreatorFactoryIsMissing() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient.builder()
                    .withHttpClient(httpClient)
                    .withObjectMapper(objectMapper);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Request body creator factory must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when ObjectMapper is missing")
        void shouldThrowNullPointerExceptionWhenObjectMapperIsMissing() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient.builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("ObjectMapper must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when using default HttpClient with missing executor")
        void shouldThrowNullPointerExceptionWhenUsingDefaultHttpClientWithMissingExecutor() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient.builder()
                    .withConnectTimeout(TEST_TIMEOUT)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSSLContext(sslContext);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Thread pool must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when using default HttpClient with missing timeout")
        void shouldThrowNullPointerExceptionWhenUsingDefaultHttpClientWithMissingTimeout() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient.builder()
                    .withThreadPool(executor)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .withSSLContext(sslContext);

            NullPointerException exception = assertThrows(NullPointerException.class, builder::build);
            assertEquals("Connect timeout must be configured", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw NullPointerException when using default HttpClient with missing SSL context")
        void shouldThrowNullPointerExceptionWhenUsingDefaultHttpClientWithMissingSSLContext() {
            FIInterfaceHTTPClient.Builder builder = FIInterfaceHTTPClient.builder()
                    .withThreadPool(executor)
                    .withConnectTimeout(TEST_TIMEOUT)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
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

            FIInterfaceHTTPClient client = builder.build();
            assertNotNull(client);
        }
    }

    @Nested
    @DisplayName("GET Request Tests")
    class GetRequestTests {

        @BeforeEach
        void setUp() throws IOException, InterruptedException {
            client = FIInterfaceHTTPClient.builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .build();

            when(httpResponse.body()).thenReturn(testResponseBody);
            when(httpResponse.statusCode()).thenReturn(200);
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(httpResponse);
        }

        @Test
        @DisplayName("Should send GET request successfully")
        void shouldSendGetRequestSuccessfully() throws IOException, InterruptedException, FIInterfaceAPIException {
            GETRequest<TestResponseBody> getRequest = GETRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .withAuthorizationHeader(authHeader)
                    .build();

            Response<TestResponseBody> response = client.get(getRequest);

            assertNotNull(response);
            assertEquals(200, response.statusCode());
            assertTrue(response.body().isPresent());
            assertEquals(testResponseBody, response.body().get());

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            assertEquals(TEST_URI, capturedRequest.uri());
            assertEquals("GET", capturedRequest.method());
            
            Optional<String> acceptHeader = capturedRequest.headers().firstValue("Accept");
            assertTrue(acceptHeader.isPresent());
            assertEquals("application/json", acceptHeader.get());

            Optional<String> authorizationHeader = capturedRequest.headers().firstValue("Authorization");
            assertTrue(authorizationHeader.isPresent());
            assertEquals("Bearer test-token", authorizationHeader.get());
        }

        @Test
        @DisplayName("Should send GET request without authorization header")
        void shouldSendGetRequestWithoutAuthorizationHeader() throws IOException, InterruptedException, FIInterfaceAPIException {
            GETRequest<TestResponseBody> getRequest = GETRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .build();

            Response<TestResponseBody> response = client.get(getRequest);

            assertNotNull(response);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> authorizationHeader = capturedRequest.headers().firstValue("Authorization");
            assertFalse(authorizationHeader.isPresent());
        }

        @Test
        @DisplayName("Should handle response with null body")
        void shouldHandleResponseWithNullBody() throws IOException, InterruptedException, FIInterfaceAPIException {
            when(httpResponse.body()).thenReturn(null);

            GETRequest<TestResponseBody> getRequest = GETRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .build();

            Response<TestResponseBody> response = client.get(getRequest);

            assertNotNull(response);
            assertEquals(200, response.statusCode());
            assertFalse(response.body().isPresent());
        }

        @Test
        @DisplayName("Should throw FIInterfaceAPIException when response body contains errors")
        void shouldThrowFIInterfaceAPIExceptionWhenResponseBodyContainsErrors() throws IOException, InterruptedException {
            Error error = new Error("E001", "Test error message", new Meta("test ID"));
            TestResponseBody bodyWithErrors = new TestResponseBody();
            bodyWithErrors.setErrors(List.of(error));
            
            when(httpResponse.body()).thenReturn(bodyWithErrors);

            GETRequest<TestResponseBody> getRequest = GETRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .build();

            FIInterfaceAPIException exception = assertThrows(FIInterfaceAPIException.class, 
                () -> client.get(getRequest));
            
            assertEquals(1, exception.getErrors().size());
            assertEquals("E001", ((Error) exception.getErrors().toArray()[0]).code());
            assertEquals("Test error message", ((Error) exception.getErrors().toArray()[0]).detail());
        }

        @Test
        @DisplayName("Should propagate IOException from HttpClient")
        void shouldPropagateIOExceptionFromHttpClient() throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new IOException("Network error"));

            GETRequest<TestResponseBody> getRequest = GETRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .build();

            assertThrows(IOException.class, () -> client.get(getRequest));
        }

        @Test
        @DisplayName("Should propagate InterruptedException from HttpClient")
        void shouldPropagateInterruptedExceptionFromHttpClient() throws IOException, InterruptedException {
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenThrow(new InterruptedException("Request interrupted"));

            GETRequest<TestResponseBody> getRequest = GETRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withResponseType(TestResponseBody.class)
                    .build();

            assertThrows(InterruptedException.class, () -> client.get(getRequest));
        }
    }

    @Nested
    @DisplayName("POST Request Tests")
    class PostRequestTests {

        @BeforeEach
        void setUp() throws IOException, InterruptedException {
            client = FIInterfaceHTTPClient.builder()
                    .withHttpClient(httpClient)
                    .withRequestBodyCreatorFactory(requestBodyCreatorFactory)
                    .withObjectMapper(objectMapper)
                    .build();

            when(httpResponse.body()).thenReturn(testResponseBody);
            when(httpResponse.statusCode()).thenReturn(201);
            when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                    .thenReturn(httpResponse);
        }

        @Test
        @DisplayName("Should send POST request successfully")
        void shouldSendPostRequestSuccessfully() throws IOException, InterruptedException, FIInterfaceAPIException {
            TestRequestBody requestBody = new TestRequestBody("test", 42);
            
            POSTRequest<TestResponseBody> postRequest = POSTRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .withAuthorizationHeader(authHeader)
                    .build();

            Response<TestResponseBody> response = client.post(postRequest);

            assertNotNull(response);
            assertEquals(201, response.statusCode());
            assertTrue(response.body().isPresent());
            assertEquals(testResponseBody, response.body().get());

            verify(requestBodyCreatorFactory).getRequestBodyCreator(MediaType.URL_ENCODED);
            verify(requestBodyCreator).createBody(requestBody);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            assertEquals(TEST_URI, capturedRequest.uri());
            assertEquals("POST", capturedRequest.method());
            
            Optional<String> acceptHeader = capturedRequest.headers().firstValue("Accept");
            assertTrue(acceptHeader.isPresent());
            assertEquals("application/json", acceptHeader.get());

            Optional<String> contentTypeHeader = capturedRequest.headers().firstValue("Content-Type");
            assertTrue(contentTypeHeader.isPresent());
            assertEquals("application/x-www-form-urlencoded", contentTypeHeader.get());

            Optional<String> authorizationHeader = capturedRequest.headers().firstValue("Authorization");
            assertTrue(authorizationHeader.isPresent());
            assertEquals("Bearer test-token", authorizationHeader.get());
        }

        @Test
        @DisplayName("Should send POST request without authorization header")
        void shouldSendPostRequestWithoutAuthorizationHeader() throws IOException, InterruptedException, FIInterfaceAPIException {
            TestRequestBody requestBody = new TestRequestBody("test", 42);
            
            POSTRequest<TestResponseBody> postRequest = POSTRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .build();

            Response<TestResponseBody> response = client.post(postRequest);

            assertNotNull(response);

            ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
            verify(httpClient).send(requestCaptor.capture(), any(HttpResponse.BodyHandler.class));

            HttpRequest capturedRequest = requestCaptor.getValue();
            Optional<String> authorizationHeader = capturedRequest.headers().firstValue("Authorization");
            assertFalse(authorizationHeader.isPresent());
        }

        @Test
        @DisplayName("Should throw FIInterfaceAPIException when POST response contains errors")
        void shouldThrowFIInterfaceAPIExceptionWhenPostResponseContainsErrors() throws IOException, InterruptedException {
            Error error = new Error("E002", "Validation error", new Meta("test ID"));
            TestResponseBody bodyWithErrors = new TestResponseBody();
            bodyWithErrors.setErrors(List.of(error));
            
            when(httpResponse.body()).thenReturn(bodyWithErrors);

            TestRequestBody requestBody = new TestRequestBody("test", 42);
            POSTRequest<TestResponseBody> postRequest = POSTRequest.<TestResponseBody>builder()
                    .withUri(TEST_URI)
                    .withRequestBody(requestBody)
                    .withRequestBodyMediaType(MediaType.URL_ENCODED)
                    .withResponseType(TestResponseBody.class)
                    .build();

            FIInterfaceAPIException exception = assertThrows(FIInterfaceAPIException.class, 
                () -> client.post(postRequest));
            
            assertEquals(1, exception.getErrors().size());
            assertEquals("E002", ((Error) exception.getErrors().toArray()[0]).code());
            assertEquals("Validation error", ((Error) exception.getErrors().toArray()[0]).detail());
        }
    }

    // Test helper classes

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
}
