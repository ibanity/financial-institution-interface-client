package org.isabel.apis.fiinterface.service.uri;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URI;
import java.net.URISyntaxException;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class URIServiceImplTest {

    private static final String BASE_URL = "https://api.example.com";
    private static final String BANKING_FILE_ID = "BF123456789";
    
    private URIServiceImpl uriService;

    @BeforeEach
    void setUp() {
        uriService = new URIServiceImpl(BASE_URL);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create instance with valid base URL")
        void shouldCreateInstanceWithValidBaseURL() {
            URIServiceImpl service = new URIServiceImpl("https://test.com");
            assertNotNull(service);
        }

        @Test
        @DisplayName("Should create instance with base URL ending with slash")
        void shouldCreateInstanceWithBaseURLEndingWithSlash() {
            URIServiceImpl service = new URIServiceImpl("https://test.com/");
            assertNotNull(service);
        }
    }

    @Nested
    @DisplayName("VOP URI Tests")
    class VopURITests {

        @Test
        @DisplayName("Should construct valid VOP URI")
        void shouldConstructValidVopURI() throws URISyntaxException {
            URI result = uriService.getVopURI(BANKING_FILE_ID);
            
            assertEquals("https://api.example.com/fi-interface/bankingfiles/BF123456789/vop", result.toString());
            assertEquals("https", result.getScheme());
            assertEquals("api.example.com", result.getHost());
            assertEquals("/fi-interface/bankingfiles/BF123456789/vop", result.getPath());
        }

        @ParameterizedTest
        @ValueSource(strings = {"BF123", "FILE_ID_WITH_UNDERSCORES", "123-456-789", "file.id.with.dots"})
        @DisplayName("Should handle various banking file ID formats")
        void shouldHandleVariousBankingFileIDFormats(String bankingFileID) throws URISyntaxException {
            URI result = uriService.getVopURI(bankingFileID);
            
            assertTrue(result.toString().contains(bankingFileID));
            assertTrue(result.toString().endsWith("/vop"));
        }

        @Test
        @DisplayName("Should handle empty banking file ID")
        void shouldHandleEmptyBankingFileID() throws URISyntaxException {
            URI result = uriService.getVopURI("");
            
            assertTrue(result.toString().endsWith("/vop"));
        }
    }

    @Nested
    @DisplayName("Signatures URI Tests")
    class SignaturesURITests {

        @Test
        @DisplayName("Should construct valid signatures URI")
        void shouldConstructValidSignaturesURI() throws URISyntaxException {
            URI result = uriService.getSignaturesURI(BANKING_FILE_ID);
            
            assertEquals("https://api.example.com/fi-interface/bankingfiles/BF123456789/signatures", result.toString());
            assertEquals("https", result.getScheme());
            assertEquals("api.example.com", result.getHost());
            assertEquals("/fi-interface/bankingfiles/BF123456789/signatures", result.getPath());
        }

        @ParameterizedTest
        @ValueSource(strings = {"SIG123", "SIGNATURE_ID", "sig-456-789", "signature.id"})
        @DisplayName("Should handle various banking file ID formats")
        void shouldHandleVariousBankingFileIDFormats(String bankingFileID) throws URISyntaxException {
            URI result = uriService.getSignaturesURI(bankingFileID);
            
            assertTrue(result.toString().contains(bankingFileID));
            assertTrue(result.toString().endsWith("/signatures"));
        }
    }

    @Nested
    @DisplayName("Banking File URI Tests")
    class BankingFileURITests {

        @Test
        @DisplayName("Should construct valid banking file URI")
        void shouldConstructValidBankingFileURI() throws URISyntaxException {
            URI result = uriService.getBankingFileURI(BANKING_FILE_ID);
            
            assertEquals("https://api.example.com/fi-interface/bankingfiles/BF123456789/content", result.toString());
            assertEquals("https", result.getScheme());
            assertEquals("api.example.com", result.getHost());
            assertEquals("/fi-interface/bankingfiles/BF123456789/content", result.getPath());
        }

        @ParameterizedTest
        @ValueSource(strings = {"FILE123", "BANKING_FILE", "file-789", "banking.file"})
        @DisplayName("Should handle various banking file ID formats")
        void shouldHandleVariousBankingFileIDFormats(String bankingFileID) throws URISyntaxException {
            URI result = uriService.getBankingFileURI(bankingFileID);
            
            assertTrue(result.toString().contains(bankingFileID));
            assertTrue(result.toString().endsWith("/content"));
        }

        @Test
        @DisplayName("Should handle special characters in banking file ID")
        void shouldHandleSpecialCharactersInBankingFileID() throws URISyntaxException {
            String specialFileID = "FILE@123#456$789";
            URI result = uriService.getBankingFileURI(specialFileID);
            
            assertNotNull(result);
            assertTrue(result.toString().endsWith("/content"));
        }
    }

    @Nested
    @DisplayName("JWKS URI Tests")
    class JwksURITests {

        @Test
        @DisplayName("Should construct valid JWKS URI")
        void shouldConstructValidJwksURI() throws URISyntaxException {
            URI result = uriService.getJwksURI();
            
            assertEquals("https://api.example.com/fi-interface/.well-known/jwks.json", result.toString());
            assertEquals("https", result.getScheme());
            assertEquals("api.example.com", result.getHost());
            assertEquals("/fi-interface/.well-known/jwks.json", result.getPath());
        }

        @Test
        @DisplayName("Should return consistent JWKS URI on multiple calls")
        void shouldReturnConsistentJwksURIOnMultipleCalls() throws URISyntaxException {
            URI result1 = uriService.getJwksURI();
            URI result2 = uriService.getJwksURI();
            
            assertEquals(result1, result2);
        }
    }

    @Nested
    @DisplayName("Token URI Tests")
    class TokenURITests {

        @Test
        @DisplayName("Should construct valid token URI")
        void shouldConstructValidTokenURI() throws URISyntaxException {
            URI result = uriService.createTokenURI();
            
            assertEquals("https://api.example.com/fi-interface/oauth2/token", result.toString());
            assertEquals("https", result.getScheme());
            assertEquals("api.example.com", result.getHost());
            assertEquals("/fi-interface/oauth2/token", result.getPath());
        }

        @Test
        @DisplayName("Should return consistent token URI on multiple calls")
        void shouldReturnConsistentTokenURIOnMultipleCalls() throws URISyntaxException {
            URI result1 = uriService.createTokenURI();
            URI result2 = uriService.createTokenURI();
            
            assertEquals(result1, result2);
        }
    }

    @Nested
    @DisplayName("Base URL Variations Tests")
    class BaseURLVariationsTests {

        @Test
        @DisplayName("Should handle base URL with trailing slash")
        void shouldHandleBaseURLWithTrailingSlash() throws URISyntaxException {
            URIServiceImpl service = new URIServiceImpl("https://api.example.com/");
            URI result = service.getVopURI(BANKING_FILE_ID);
            
            assertEquals("https://api.example.com/fi-interface/bankingfiles/BF123456789/vop", result.toString());
        }

        @Test
        @DisplayName("Should handle base URL with path")
        void shouldHandleBaseURLWithPath() throws URISyntaxException {
            URIServiceImpl service = new URIServiceImpl("https://api.example.com/v1");
            URI result = service.getVopURI(BANKING_FILE_ID);
            
            assertEquals("https://api.example.com/fi-interface/bankingfiles/BF123456789/vop", result.toString());
        }

        @Test
        @DisplayName("Should handle base URL with path and trailing slash")
        void shouldHandleBaseURLWithPathAndTrailingSlash() throws URISyntaxException {
            URIServiceImpl service = new URIServiceImpl("https://api.example.com/v1/");
            URI result = service.getVopURI(BANKING_FILE_ID);
            
            assertEquals("https://api.example.com/fi-interface/bankingfiles/BF123456789/vop", result.toString());
        }

        @Test
        @DisplayName("Should handle different protocol")
        void shouldHandleDifferentProtocol() throws URISyntaxException {
            URIServiceImpl service = new URIServiceImpl("http://localhost:8080");
            URI result = service.getJwksURI();
            
            assertEquals("http://localhost:8080/fi-interface/.well-known/jwks.json", result.toString());
            assertEquals("http", result.getScheme());
            assertEquals("localhost", result.getHost());
            assertEquals(8080, result.getPort());
        }
    }

    @Nested
    @DisplayName("URI Syntax Exception Tests")
    class URISyntaxExceptionTests {

        @Test
        @DisplayName("Should throw URISyntaxException for invalid base URL")
        void shouldThrowURISyntaxExceptionForInvalidBaseURL() {
            URIServiceImpl service = new URIServiceImpl("invalid://url with spaces");
            
            assertThrows(URISyntaxException.class, () -> service.getVopURI(BANKING_FILE_ID));
            assertThrows(URISyntaxException.class, () -> service.getSignaturesURI(BANKING_FILE_ID));
            assertThrows(URISyntaxException.class, () -> service.getBankingFileURI(BANKING_FILE_ID));
            assertThrows(URISyntaxException.class, () -> service.getJwksURI());
            assertThrows(URISyntaxException.class, () -> service.createTokenURI());
        }
    }

    @Nested
    @DisplayName("Integration Tests")
    class IntegrationTests {

        @Test
        @DisplayName("Should construct all URIs consistently with same base URL")
        void shouldConstructAllURIsConsistentlyWithSameBaseURL() throws URISyntaxException {
            String expectedBaseUri = "https://api.example.com";
            
            URI vopUri = uriService.getVopURI(BANKING_FILE_ID);
            URI signaturesUri = uriService.getSignaturesURI(BANKING_FILE_ID);
            URI bankingFileUri = uriService.getBankingFileURI(BANKING_FILE_ID);
            URI jwksUri = uriService.getJwksURI();
            URI tokenUri = uriService.createTokenURI();
            
            assertTrue(vopUri.toString().startsWith(expectedBaseUri));
            assertTrue(signaturesUri.toString().startsWith(expectedBaseUri));
            assertTrue(bankingFileUri.toString().startsWith(expectedBaseUri));
            assertTrue(jwksUri.toString().startsWith(expectedBaseUri));
            assertTrue(tokenUri.toString().startsWith(expectedBaseUri));
        }

        @Test
        @DisplayName("Should construct different URIs for different banking file IDs")
        void shouldConstructDifferentURIsForDifferentBankingFileIDs() throws URISyntaxException {
            String fileId1 = "FILE001";
            String fileId2 = "FILE002";
            
            URI vopUri1 = uriService.getVopURI(fileId1);
            URI vopUri2 = uriService.getVopURI(fileId2);
            URI sigUri1 = uriService.getSignaturesURI(fileId1);
            URI sigUri2 = uriService.getSignaturesURI(fileId2);
            URI fileUri1 = uriService.getBankingFileURI(fileId1);
            URI fileUri2 = uriService.getBankingFileURI(fileId2);
            
            assertNotEquals(vopUri1, vopUri2);
            assertNotEquals(sigUri1, sigUri2);
            assertNotEquals(fileUri1, fileUri2);
            
            assertTrue(vopUri1.toString().contains(fileId1));
            assertTrue(vopUri2.toString().contains(fileId2));
        }
    }
}
