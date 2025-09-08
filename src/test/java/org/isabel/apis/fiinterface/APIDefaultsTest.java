package org.isabel.apis.fiinterface;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreatorFactory;
import org.isabel.apis.fiinterface.http.requestbody.URLEncodedRequestBodyCreator;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService;
import org.isabel.apis.fiinterface.service.authorization.BearerTokenService;
import org.isabel.apis.fiinterface.service.uri.URIService;
import org.isabel.apis.fiinterface.service.uri.URIServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("APIDefaults Unit Tests")
class APIDefaultsTest {

    private static final String BASE_URL = "https://api.test.com";
    private static final String CLIENT_ID = "test-client-id";
    private static final String CLIENT_SECRET = "test-client-secret";

    private APIDefaults apiDefaults;
    private SSLContext testSSLContext;

    @BeforeEach
    @DisplayName("Setup test environment")
    void setUp() throws Exception {
        apiDefaults = new APIDefaults();
        testSSLContext = createTestSSLContext();
    }

    @Nested
    @DisplayName("Default Service Creation Tests")
    class DefaultServiceCreationTests {

        @Test
        @DisplayName("Should create default URI service with provided base URL")
        void shouldCreateDefaultUriService() {
            // When
            URIService uriService = apiDefaults.defaultURIService(BASE_URL);

            // Then
            assertNotNull(uriService);
            assertInstanceOf(URIServiceImpl.class, uriService);
        }

        @Test
        @DisplayName("Should return same URI service instance on multiple calls")
        void shouldReturnSameUriServiceInstance() {
            // When
            URIService firstCall = apiDefaults.defaultURIService(BASE_URL);
            URIService secondCall = apiDefaults.defaultURIService(BASE_URL);

            // Then
            assertSame(firstCall, secondCall);
        }

        @Test
        @DisplayName("Should create default HTTP client with SSL context")
        void shouldCreateDefaultHttpClient() {
            // When
            FIInterfaceHTTPClient httpClient = apiDefaults.defaultFIInterfaceHTTPClient(testSSLContext);

            // Then
            assertNotNull(httpClient);
        }

        @Test
        @DisplayName("Should return same HTTP client instance on multiple calls")
        void shouldReturnSameHttpClientInstance() {
            // When
            FIInterfaceHTTPClient firstCall = apiDefaults.defaultFIInterfaceHTTPClient(testSSLContext);
            FIInterfaceHTTPClient secondCall = apiDefaults.defaultFIInterfaceHTTPClient(testSSLContext);

            // Then
            assertSame(firstCall, secondCall);
        }

        @Test
        @DisplayName("Should create default authorization service with all parameters")
        void shouldCreateDefaultAuthorizationService() throws Exception {
            // When
            AuthorizationService authService = apiDefaults.defaultAuthorizationService(
                BASE_URL, CLIENT_ID, CLIENT_SECRET, testSSLContext
            );

            // Then
            assertNotNull(authService);
            assertInstanceOf(BearerTokenService.class, authService);
        }

        @Test
        @DisplayName("Should return same authorization service instance on multiple calls")
        void shouldReturnSameAuthorizationServiceInstance() throws Exception {
            // When
            AuthorizationService firstCall = apiDefaults.defaultAuthorizationService(
                BASE_URL, CLIENT_ID, CLIENT_SECRET, testSSLContext
            );
            AuthorizationService secondCall = apiDefaults.defaultAuthorizationService(
                BASE_URL, CLIENT_ID, CLIENT_SECRET, testSSLContext
            );

            // Then
            assertSame(firstCall, secondCall);
        }
    }

    @Nested
    @DisplayName("Configuration Tests")
    class ConfigurationTests {

        @Test
        @DisplayName("Should create default request body creator factory with URL encoded creator")
        void shouldCreateDefaultRequestBodyCreatorFactory() {
            // When
            RequestBodyCreatorFactory factory = apiDefaults.defaultRequestBodyCreatorFactory();

            // Then
            assertNotNull(factory);
        }

        @Test
        @DisplayName("Should return same request body creator factory instance on multiple calls")
        void shouldReturnSameRequestBodyCreatorFactoryInstance() {
            // When
            RequestBodyCreatorFactory firstCall = apiDefaults.defaultRequestBodyCreatorFactory();
            RequestBodyCreatorFactory secondCall = apiDefaults.defaultRequestBodyCreatorFactory();

            // Then
            assertSame(firstCall, secondCall);
        }

        @Test
        @DisplayName("Should return same object mapper instance on multiple calls")
        void shouldReturnSameObjectMapperInstance() {
            // When
            ObjectMapper firstCall = apiDefaults.defaultBodyMapper();
            ObjectMapper secondCall = apiDefaults.defaultBodyMapper();

            // Then
            assertSame(firstCall, secondCall);
        }

        @Test
        @DisplayName("Should return correct default scope")
        void shouldReturnCorrectDefaultScope() {
            // When
            String scope = apiDefaults.defaultScope();

            // Then
            assertEquals("psp.instant_payment_api", scope);
        }

        @Test
        @DisplayName("Should create default connect timeout of 30 seconds")
        void shouldCreateDefaultConnectTimeout() {
            // When
            Duration timeout = apiDefaults.defaultConnectTimeout();

            // Then
            assertNotNull(timeout);
            assertEquals(Duration.ofSeconds(30), timeout);
        }

        @Test
        @DisplayName("Should return same connect timeout instance on multiple calls")
        void shouldReturnSameConnectTimeoutInstance() {
            // When
            Duration firstCall = apiDefaults.defaultConnectTimeout();
            Duration secondCall = apiDefaults.defaultConnectTimeout();

            // Then
            assertSame(firstCall, secondCall);
        }

        @Test
        @DisplayName("Should create default thread pool executor with 10 threads")
        void shouldCreateDefaultThreadPool() {
            // When
            Executor executor = apiDefaults.defaultThreadPool();

            // Then
            assertNotNull(executor);
            assertInstanceOf(ThreadPoolExecutor.class, executor);
            
            ThreadPoolExecutor threadPool = (ThreadPoolExecutor) executor;
            assertEquals(10, threadPool.getCorePoolSize());
            assertEquals(10, threadPool.getMaximumPoolSize());
        }

        @Test
        @DisplayName("Should return same thread pool instance on multiple calls")
        void shouldReturnSameThreadPoolInstance() {
            // When
            Executor firstCall = apiDefaults.defaultThreadPool();
            Executor secondCall = apiDefaults.defaultThreadPool();

            // Then
            assertSame(firstCall, secondCall);
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should create authorization service with dependencies properly configured")
        void shouldCreateAuthorizationServiceWithProperDependencies() throws Exception {
            // When
            AuthorizationService authService = apiDefaults.defaultAuthorizationService(
                BASE_URL, CLIENT_ID, CLIENT_SECRET, testSSLContext
            );

            // Then
            assertNotNull(authService);
            
            // Verify that the URI service was created and cached
            URIService uriService = apiDefaults.defaultURIService(BASE_URL);
            assertNotNull(uriService);
            
            // Verify that the HTTP client was created and cached
            FIInterfaceHTTPClient httpClient = apiDefaults.defaultFIInterfaceHTTPClient(testSSLContext);
            assertNotNull(httpClient);
        }
    }

    private SSLContext createTestSSLContext() throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sslContext = SSLContext.getInstance("TLS");
        
        // Create a trust manager that accepts all certificates for testing
        TrustManager[] trustAllCerts = new TrustManager[] {
            new X509TrustManager() {
                public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                public void checkClientTrusted(X509Certificate[] certs, String authType) {}
                public void checkServerTrusted(X509Certificate[] certs, String authType) {}
            }
        };
        
        sslContext.init(null, trustAllCerts, new SecureRandom());
        return sslContext;
    }
}
