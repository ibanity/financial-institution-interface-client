# FI Interface Java API

Java client library for the FI Interface API. Provides access to VOP (Verification of Payee) data, digital signatures, JWKS (JSON Web Key Set), and banking file downloads.

## Requirements

- Java 17 or higher
- Client certificates for mutual TLS authentication
- OAuth 2.0 client credentials

## Installation

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>org.isabel.apis</groupId>
    <artifactId>fi-interface-java</artifactId>
    <version>2.0-SNAPSHOT</version>
</dependency>
```

## Usage with Default Settings

The API client uses default implementations for HTTP handling, URI construction, and OAuth 2.0 authentication. You only need to provide the required credentials and SSL context:

```java
import org.isabel.apis.fiinterface.FIInterfaceAPI;
import org.isabel.apis.fiinterface.dto.in.*;
import org.isabel.apis.fiinterface.service.tls.MutualTLSService;

// Setup SSL context for mutual TLS
MutualTLSService tlsService = MutualTLSService
        .builder()
        .withPrivateKeyPath("/path/to/private-key.pem")
        .withPublicKeyPath("/path/to/certificate-chain.pem")
        .withPassword("keystore-password")
        .build();

SSLContext sslContext = tlsService.loadKeys();

// Create API client
FIInterfaceAPI api = FIInterfaceAPI
        .builder()
        .withBaseUrl("https://api.example.com")
        .withClientID("your-client-id")
        .withClientSecret("your-client-secret")
        .withSSLContext(sslContext)
        .build();

// Make API calls
Response<Vops> vopsResponse = api.getVops("banking-file-id");
Response<Signatures> signaturesResponse = api.getSignatures("banking-file-id");
Response<Jwks> jwksResponse = api.getJwks();
Response<InputStream> fileResponse = api.getBankingFile("banking-file-id");

CreatePaymentStatusReportRequestBody requestBody = new CreatePaymentStatusReportRequestBody();
Response<Empty> statusReportResponse = api.createPaymentStatusReport("banking-file-id", requestBody);
```

## Custom Service Injection

You can replace the default implementations with custom services for authentication, HTTP handling, and URI construction:

```java
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService;
import org.isabel.apis.fiinterface.service.uri.URIService;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;

// Custom authorization service
AuthorizationService customAuth = new CustomAuthorizationService();

// Custom URI service
URIService customUriService = new CustomURIService();

// Custom HTTP client
FIInterfaceHTTPClient customHttpClient = FIInterfaceHTTPClient
        .builder()
        .withThreadPool(Executors.newFixedThreadPool(20))
        .withConnectTimeout(Duration.ofSeconds(60))
        .withRequestBodyCreatorFactory(new RequestBodyCreatorFactory())
        .withObjectMapper(new ObjectMapper())
        .withSSLContext(sslContext)
        .build();

// Build API client with custom services
FIInterfaceAPI api = FIInterfaceAPI
        .builder()
        .withBaseUrl("https://api.example.com")
        .withAuthorizationService(customAuth)
        .withUriService(customUriService)
        .withHttpClient(customHttpClient)
        .withSignatureKeyId("your-key-id")
        .withSignaturePrivateKeyPath("/path/to/signing-private-key.pem")
        .build();
```

## Mutual TLS Setup

The API requires client certificate authentication. Use `MutualTLSService` to load certificates and create the SSL context:

```java
import org.isabel.apis.fiinterface.service.tls.MutualTLSService;

MutualTLSService tlsService = MutualTLSService
        .builder()
        .withPrivateKeyPath("/path/to/private-key.pem")    // PKCS#8 PEM format (decrypted)
        .withPublicKeyPath("/path/to/certificate.pem")     // X.509 PEM format  
        .withPassword("keystore-password")
        .build();

SSLContext sslContext = tlsService.loadKeys();
```

Certificate requirements:
- Private key in PKCS#8 PEM format (must be decrypted and not protected by a passphrase)
- Certificate chain in X.509 PEM format
- Password for keystore protection

**Important**: The private key file must be decrypted before loading. If your private key is encrypted with a passphrase, you must decrypt it first:

```bash
# Decrypt an encrypted private key (remove passphrase protection)
openssl rsa -in encrypted-private-key.pem -out decrypted-private-key.pem
```

## HTTP Signatures

The FI Interface API uses HTTP signatures to ensure message integrity and authenticity. The client automatically handles the signing process for all requests that require it.

### Overview

HTTP signatures provide a way to digitally sign HTTP requests by creating a cryptographic signature of specific request components (headers, request target, message body digest). This ensures:

- **Message Integrity**: Verification that the request has not been tampered with
- **Authentication**: Proof of the sender's identity
- **Non-repudiation**: Prevention of denial of message transmission

### Automatic Signature Generation

The API client automatically generates HTTP signatures for requests when configured with signature and digest services. You have two options:

**Option 1: Use Default Implementations**

You don't need to implement the `SignatureService` and `DigestService` yourself. The API provides default implementations that you can use by simply providing the key ID and private key path:

```java
// Create API client with default signature services
FIInterfaceAPI api = FIInterfaceAPI
        .builder()
        .withBaseUrl("https://api.example.com")
        .withClientID("your-client-id")
        .withClientSecret("your-client-secret")
        .withSSLContext(sslContext)
        .withSignatureKeyId("your-key-id")
        .withSignaturePrivateKeyPath("/path/to/signing-private-key.pem")
        .build();
```

**Option 2: Custom Implementations**

Alternatively, you can provide your own custom signature and digest services:

```java
import org.isabel.apis.fiinterface.service.integrity.SignatureService;
import org.isabel.apis.fiinterface.service.integrity.DigestService;

// Create API client with custom signature services
FIInterfaceAPI api = FIInterfaceAPI
        .builder()
        .withBaseUrl("https://api.example.com")
        .withClientID("your-client-id")
        .withClientSecret("your-client-secret")
        .withSSLContext(sslContext)
        .withSignatureService(customSignatureService)
        .withDigestService(customDigestService)
        .build();
```

### Custom Signature Service

You can implement a custom signature service by implementing the `SignatureService` interface:

```java
import org.isabel.apis.fiinterface.service.integrity.SignatureService;
import org.isabel.apis.fiinterface.http.dto.Signable;

public class CustomSignatureService implements SignatureService {
    
    @Override
    public void sign(Signable signable, String digest) {
        // Generate signature based on request components
        String signature = generateSignature(signable, digest);
        
        // Add signature to request headers
        signable.addHeader("Signature", signature);
    }
    
    private String generateSignature(Signable signable, String digest) {
        // Implementation depends on your signature algorithm
        // Typically involves signing a string constructed from:
        // - Request method and target
        // - Relevant headers
        // - Message digest
        return "your-signature-implementation";
    }
}
```

### Custom Digest Service

Implement a custom digest service by implementing the `DigestService` interface:

```java
import org.isabel.apis.fiinterface.service.integrity.DigestService;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class CustomDigestService implements DigestService {
    
    @Override
    public String createDigest(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return "SHA-256=" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create digest", e);
        }
    }
}
```

### Signature Components

The HTTP signature typically includes:

- **Request Target**: HTTP method and path (e.g., `POST /api/vops`)
- **Host Header**: Target server hostname
- **Created Header**: Request timestamp
- **Digest**: Hash of the request body (for POST/PUT requests)

### Security Considerations

- **Key Management**: Ensure private keys used for signing are securely stored and managed
- **Clock Synchronization**: Maintain accurate system time for date-based signature validation

## API Methods

- `getVops(String bankingFileID)` - Retrieve VOP data
- `getSignatures(String bankingFileID)` - Retrieve digital signatures
- `getJwks()` - Retrieve JSON Web Key Set
- `getBankingFile(String bankingFileID)` - Download banking file as InputStream
- `createPaymentStatusReport(String bankingFileID, CreatePaymentStatusReportRequestBody body)` - Create payment status report

## Error Handling

The API uses exception-based error handling for all error scenarios:

### FIInterfaceAPIException

This exception is thrown when the server returns a 4xx or 5xx HTTP status code. The exception may contain detailed error information if the response body includes an `errors` field, or it may have an empty error list if no detailed error information is provided:

```java
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;

try {
    Response<Vops> response = api.getVops("banking-file-id");
} catch (FIInterfaceAPIException e) {
    // Handle API errors - check if detailed error information is available
    if (!e.getErrors().isEmpty()) {
        // Response contained detailed error information
        e.getErrors().forEach(error -> {
            System.err.println("Error Code: " + error.code());
            System.err.println("Error Detail: " + error.detail());
            System.err.println("Error Meta: " + error.meta());
        });
    } else {
        // Server returned error status but no detailed error information
        System.err.println("API returned an error status without detailed information");
    }
}
```

## Building

```bash
mvn clean compile
mvn clean package
```

## Testing

Run the test suite:

```bash
mvn test
```

## License

This project is licensed under the terms specified in the LICENSE file.

