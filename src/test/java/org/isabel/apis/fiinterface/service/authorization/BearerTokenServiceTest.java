package org.isabel.apis.fiinterface.service.authorization;

import org.isabel.apis.fiinterface.dto.in.Response;
import org.isabel.apis.fiinterface.dto.in.Token;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.dto.POSTRequest;
import org.isabel.apis.fiinterface.service.uri.URIService;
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

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BearerTokenServiceTest {

    private static final String CLIENT_ID = "test-client-id";
    private static final String CLIENT_SECRET = "test-client-secret";
    private static final String SCOPE = "test-scope";
    private static final String ACCESS_TOKEN = "test-access-token";
    private static final int EXPIRES_IN = 3600;
    private static final URI TOKEN_URI = URI.create("https://api.example.com/token");
    @Mock
    private URIService uriService;
    @Mock
    private FIInterfaceHTTPClient httpClient;
    private Token token;
    private Response<Token> tokenResponse;
    private BearerTokenService bearerTokenService;

    @BeforeEach
    void setUp()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
        token = new Token();
        token.setAccessToken(ACCESS_TOKEN);
        token.setTokenType("Bearer");
        token.setExpiresIn(EXPIRES_IN);
        token.setScope(SCOPE);

        tokenResponse = new Response<>(token, 200);

        when(uriService.createTokenURI()).thenReturn(TOKEN_URI);
        when(httpClient.post(any(POSTRequest.class))).thenReturn(tokenResponse);

        bearerTokenService = BearerTokenService
                .builder()
                .withUriService(uriService)
                .withClientID(CLIENT_ID)
                .withClientSecret(CLIENT_SECRET)
                .withScope(SCOPE)
                .withFiInterfaceHTTPClient(httpClient)
                .build();
    }

    @Nested
    @DisplayName("Builder Tests")
    class BuilderTests {

        @Test
        @DisplayName("Should create BearerTokenService with all required fields")
        void shouldCreateBearerTokenServiceWithAllRequiredFields()
                throws IOException, URISyntaxException, InterruptedException {
            BearerTokenService service = BearerTokenService
                    .builder()
                    .withUriService(uriService)
                    .withClientID(CLIENT_ID)
                    .withClientSecret(CLIENT_SECRET)
                    .withScope(SCOPE)
                    .withFiInterfaceHTTPClient(httpClient)
                    .build();

            assertNotNull(service);
        }

        @Test
        @DisplayName("Should throw NullPointerException when URIService is missing")
        void shouldThrowNullPointerExceptionWhenUriServiceIsMissing() {
            BearerTokenService.Builder builder = BearerTokenService
                    .builder()
                    .withClientID(CLIENT_ID)
                    .withClientSecret(CLIENT_SECRET)
                    .withScope(SCOPE)
                    .withFiInterfaceHTTPClient(httpClient);

            assertThrows(NullPointerException.class, builder::build);
        }

        @Test
        @DisplayName("Should throw NullPointerException when client ID is missing")
        void shouldThrowNullPointerExceptionWhenClientIdIsMissing() {
            BearerTokenService.Builder builder = BearerTokenService
                    .builder()
                    .withUriService(uriService)
                    .withClientSecret(CLIENT_SECRET)
                    .withScope(SCOPE)
                    .withFiInterfaceHTTPClient(httpClient);

            assertThrows(NullPointerException.class, builder::build);
        }

        @Test
        @DisplayName("Should throw NullPointerException when client secret is missing")
        void shouldThrowNullPointerExceptionWhenClientSecretIsMissing() {
            BearerTokenService.Builder builder = BearerTokenService
                    .builder()
                    .withUriService(uriService)
                    .withClientID(CLIENT_ID)
                    .withScope(SCOPE)
                    .withFiInterfaceHTTPClient(httpClient);

            assertThrows(NullPointerException.class, builder::build);
        }

        @Test
        @DisplayName("Should throw NullPointerException when scope is missing")
        void shouldThrowNullPointerExceptionWhenScopeIsMissing() {
            BearerTokenService.Builder builder = BearerTokenService
                    .builder()
                    .withUriService(uriService)
                    .withClientID(CLIENT_ID)
                    .withClientSecret(CLIENT_SECRET)
                    .withFiInterfaceHTTPClient(httpClient);

            assertThrows(NullPointerException.class, builder::build);
        }

        @Test
        @DisplayName("Should throw NullPointerException when HTTP client is missing")
        void shouldThrowNullPointerExceptionWhenHttpClientIsMissing() {
            BearerTokenService.Builder builder = BearerTokenService
                    .builder()
                    .withUriService(uriService)
                    .withClientID(CLIENT_ID)
                    .withClientSecret(CLIENT_SECRET)
                    .withScope(SCOPE);

            assertThrows(NullPointerException.class, builder::build);
        }

        @Test
        @DisplayName("Should support method chaining in builder pattern")
        void shouldSupportMethodChainingInBuilderPattern()
                throws IOException, URISyntaxException, InterruptedException {
            BearerTokenService.Builder builder = BearerTokenService.builder();

            // Test that each builder method returns the same builder instance
            assertSame(builder, builder.withUriService(uriService));
            assertSame(builder, builder.withClientID(CLIENT_ID));
            assertSame(builder, builder.withClientSecret(CLIENT_SECRET));
            assertSame(builder, builder.withScope(SCOPE));
            assertSame(builder, builder.withFiInterfaceHTTPClient(httpClient));

            BearerTokenService service = builder.build();
            assertNotNull(service);
        }

        @Test
        @DisplayName("Should create builder instance via static method")
        void shouldCreateBuilderInstanceViaStaticMethod() {
            BearerTokenService.Builder builder = BearerTokenService.builder();
            assertNotNull(builder);
        }

        @Test
        @DisplayName("Should allow null values for optional fields during building")
        void shouldAllowNullValuesForOptionalFieldsDuringBuilding() {
            // This test verifies that the builder doesn't immediately fail with null values
            // but rather validates them during build()
            BearerTokenService.Builder builder = BearerTokenService.builder();

            assertDoesNotThrow(() -> builder.withUriService(null));
            assertDoesNotThrow(() -> builder.withClientID(null));
            assertDoesNotThrow(() -> builder.withClientSecret(null));
            assertDoesNotThrow(() -> builder.withScope(null));
            assertDoesNotThrow(() -> builder.withFiInterfaceHTTPClient(null));
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should successfully refresh token and make HTTP request")
        void shouldSuccessfullyRefreshTokenAndMakeHttpRequest()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            bearerTokenService.refresh();

            verify(httpClient).post(any(POSTRequest.class));
            // Verify token values directly using real Token instance
            assertEquals(ACCESS_TOKEN, token.accessToken());
            assertEquals(EXPIRES_IN, token.expiresIn());
            assertEquals("Bearer", token.tokenType());
            assertEquals(SCOPE, token.scope());
        }

        @Test
        @DisplayName("Should throw IllegalStateException when response body is empty")
        void shouldThrowIllegalStateExceptionWhenResponseBodyIsEmpty()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            // Create real Response with empty body
            Response<Token> emptyResponse = new Response<>(Optional.empty(), 400);
            when(httpClient.post(any(POSTRequest.class))).thenReturn(emptyResponse);

            assertThrows(IllegalStateException.class, () -> bearerTokenService.refresh());
        }

        @Test
        @DisplayName("Should propagate IOException when HTTP request fails")
        void shouldPropagateIOExceptionWhenHttpRequestFails()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            when(httpClient.post(any(POSTRequest.class))).thenThrow(new IOException("Network error"));

            assertThrows(IOException.class, () -> bearerTokenService.refresh());
        }

        @Test
        @DisplayName("Should propagate InterruptedException when request is interrupted")
        void shouldPropagateInterruptedExceptionWhenRequestIsInterrupted()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            when(httpClient.post(any(POSTRequest.class))).thenThrow(new InterruptedException("Interrupted"));

            assertThrows(InterruptedException.class, () -> bearerTokenService.refresh());
        }

        @Test
        @DisplayName("Should propagate URISyntaxException when URI creation fails")
        void shouldPropagateURISyntaxExceptionWhenUriCreationFails()
                throws URISyntaxException {
            when(uriService.createTokenURI()).thenThrow(new URISyntaxException("invalid", "Invalid URI"));

            assertThrows(URISyntaxException.class, () -> bearerTokenService.refresh());
        }

        @Test
        @DisplayName("Should propagate FIInterfaceAPIException when API call fails")
        void shouldPropagateFIInterfaceAPIExceptionWhenApiCallFails()
                throws IOException, InterruptedException, FIInterfaceAPIException {
            FIInterfaceAPIException apiException = new FIInterfaceAPIException(400, Collections.emptyList());
            when(httpClient.post(any(POSTRequest.class))).thenThrow(apiException);

            FIInterfaceAPIException thrown =
                    assertThrows(FIInterfaceAPIException.class, () -> bearerTokenService.refresh());
            assertEquals(400, thrown.getStatusCode());
        }

        @Test
        @DisplayName("Should return valid authorization header after token refresh")
        void shouldReturnValidAuthorizationHeaderAfterTokenRefresh()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            bearerTokenService.refresh();

            AuthorizationService.AuthorizationHeader header = bearerTokenService.getAuthorizationHeader();

            assertNotNull(header);
            assertEquals("Authorization", header.name());
            assertEquals("Bearer " + ACCESS_TOKEN, header.value());

            verify(httpClient).post(any(POSTRequest.class));
        }

        @Test
        @DisplayName("Should not refresh token when it has not expired")
        void shouldNotRefreshTokenWhenItHasNotExpired()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            bearerTokenService.refresh();
            bearerTokenService.getAuthorizationHeader();
            reset(httpClient);

            // Second call should not refresh if token is not expired
            AuthorizationService.AuthorizationHeader header = bearerTokenService.getAuthorizationHeader();

            assertNotNull(header);
            assertEquals("Authorization", header.name());
            assertEquals("Bearer " + ACCESS_TOKEN, header.value());
            verify(httpClient, never()).post(any(POSTRequest.class));
        }

        @Test
        @DisplayName("Should create proper POST request with correct parameters")
        void shouldCreateProperPostRequestWithCorrectParameters()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            ArgumentCaptor<POSTRequest> requestCaptor = ArgumentCaptor.forClass(POSTRequest.class);

            bearerTokenService.refresh();

            verify(httpClient).post(requestCaptor.capture());
            POSTRequest<?> capturedRequest = requestCaptor.getValue();

            assertEquals(TOKEN_URI, capturedRequest.uri());
            assertNotNull(capturedRequest.authorizationHeader());
            assertNotNull(capturedRequest.requestBody());
            assertEquals(Token.class, capturedRequest.responseType());
        }

        @Test
        @DisplayName("Should generate valid Basic authentication header")
        void shouldGenerateValidBasicAuthenticationHeader()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            ArgumentCaptor<POSTRequest> requestCaptor = ArgumentCaptor.forClass(POSTRequest.class);

            bearerTokenService.refresh();

            verify(httpClient).post(requestCaptor.capture());
            POSTRequest<?> capturedRequest = requestCaptor.getValue();

            AuthorizationService.AuthorizationHeader authHeader = capturedRequest
                    .authorizationHeader()
                    .get();
            assertNotNull(authHeader);
            assertEquals("Authorization", authHeader.name());
            assertTrue(authHeader
                               .value()
                               .startsWith("Basic "));

            // Verify the Basic auth is properly encoded
            String encodedCredentials = authHeader
                    .value()
                    .substring("Basic ".length());
            String decodedCredentials = new String(java.util.Base64
                                                           .getDecoder()
                                                           .decode(encodedCredentials));
            assertEquals(CLIENT_ID + ":" + CLIENT_SECRET, decodedCredentials);
        }

        @Test
        @DisplayName("Should calculate token expiry time correctly")
        void shouldCalculateTokenExpiryTimeCorrectly()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            bearerTokenService.refresh();

            // The expiry time should be calculated correctly with buffer
            // We can't directly test the private field, but we can test behavior
            // by calling getAuthorizationHeader again and verifying no refresh occurs
            reset(httpClient);
            bearerTokenService.getAuthorizationHeader();
            verify(httpClient, never()).post(any(POSTRequest.class));
        }

        @Test
        @DisplayName("Should handle token response with different status codes")
        void shouldHandleTokenResponseWithDifferentStatusCodes()
                throws IOException, InterruptedException, FIInterfaceAPIException, URISyntaxException {
            // Create real Response with different status code
            Response<Token> successResponse = new Response<>(token, 201);
            when(httpClient.post(any(POSTRequest.class))).thenReturn(successResponse);

            assertDoesNotThrow(() -> bearerTokenService.refresh());

            AuthorizationService.AuthorizationHeader header = bearerTokenService.getAuthorizationHeader();
            assertEquals("Bearer " + ACCESS_TOKEN, header.value());
        }

        @Test
        @DisplayName("Should handle token with different token types")
        void shouldHandleTokenWithDifferentTokenTypes()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            // Create real Token with different token type
            Token customToken = new Token();
            customToken.setAccessToken("custom-token");
            customToken.setTokenType("CustomBearer");
            customToken.setExpiresIn(7200);
            customToken.setScope("custom-scope");

            Response<Token> customResponse = new Response<>(customToken, 200);
            when(httpClient.post(any(POSTRequest.class))).thenReturn(customResponse);

            bearerTokenService.refresh();

            AuthorizationService.AuthorizationHeader header = bearerTokenService.getAuthorizationHeader();
            assertEquals("Bearer custom-token", header.value());
        }

        @Test
        @DisplayName("Should handle multiple consecutive refresh calls")
        void shouldHandleMultipleConsecutiveRefreshCalls()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            // First refresh
            bearerTokenService.refresh();
            AuthorizationService.AuthorizationHeader header1 = bearerTokenService.getAuthorizationHeader();

            // Second refresh
            bearerTokenService.refresh();
            AuthorizationService.AuthorizationHeader header2 = bearerTokenService.getAuthorizationHeader();

            assertEquals(header1.value(), header2.value());
            verify(httpClient, times(2)).post(any(POSTRequest.class));
        }

        @Test
        @DisplayName("Should automatically refresh token when expired during getAuthorizationHeader call")
        void shouldAutomaticallyRefreshTokenWhenExpiredDuringGetAuthorizationHeaderCall()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            // Create a token with very short expiry time to simulate expired token
            Token expiredToken = new Token();
            expiredToken.setAccessToken("expired-token");
            expiredToken.setTokenType("Bearer");
            expiredToken.setExpiresIn(1); // 1 second expiry
            expiredToken.setScope(SCOPE);

            Token refreshedToken = new Token();
            refreshedToken.setAccessToken("refreshed-token");
            refreshedToken.setTokenType("Bearer");
            refreshedToken.setExpiresIn(EXPIRES_IN);
            refreshedToken.setScope(SCOPE);

            Response<Token> expiredResponse = new Response<>(expiredToken, 200);
            Response<Token> refreshedResponse = new Response<>(refreshedToken, 200);

            // First call returns expired token, second call returns refreshed token
            when(httpClient.post(any(POSTRequest.class)))
                    .thenReturn(expiredResponse)
                    .thenReturn(refreshedResponse);

            // Initial refresh with expired token
            bearerTokenService.refresh();

            // Reset mock to track subsequent calls
            reset(httpClient);
            when(httpClient.post(any(POSTRequest.class))).thenReturn(refreshedResponse);

            // Call getAuthorizationHeader - should automatically refresh due to expiry
            AuthorizationService.AuthorizationHeader header = bearerTokenService.getAuthorizationHeader();

            // Verify that refresh was called automatically
            verify(httpClient).post(any(POSTRequest.class));

            // Verify the header contains the refreshed token
            assertNotNull(header);
            assertEquals("Authorization", header.name());
            assertEquals("Bearer refreshed-token", header.value());
        }
    }
}
