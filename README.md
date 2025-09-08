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
MutualTLSService tlsService = MutualTLSService.builder()
    .withPrivateKeyPath("/path/to/private-key.pem")
    .withPublicKeyPath("/path/to/certificate-chain.pem")
    .withPassword("keystore-password")
    .build();

SSLContext sslContext = tlsService.loadKeys();

// Create API client
FIInterfaceAPI api = FIInterfaceAPI.builder()
    .withBaseUrl("https://api.example.com")
    .withClientID("your-client-id")
    .withClientSecret("your-client-secret")
    .withSSLContext(sslContext)
    .build();

// Make API calls
Response<Vops> vopsResponse = api.getVops("banking-file-id");
Response<Signatures> signaturesResponse = api.getSignatures("banking-file-id");
Response<Jwks> jwksResponse = api.getJwks();
Response<File> fileResponse = api.getBankingFile("banking-file-id");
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
FIInterfaceHTTPClient customHttpClient = FIInterfaceHTTPClient.builder()
    .withThreadPool(Executors.newFixedThreadPool(20))
    .withConnectTimeout(Duration.ofSeconds(60))
    .withRequestBodyCreatorFactory(new RequestBodyCreatorFactory())
    .withObjectMapper(new ObjectMapper())
    .withSSLContext(sslContext)
    .build();

// Build API client with custom services
FIInterfaceAPI api = FIInterfaceAPI.builder()
    .withBaseUrl("https://api.example.com")
    .withAuthorizationService(customAuth)
    .withUriService(customUriService)
    .withHttpClient(customHttpClient)
    .build();
```

## Mutual TLS Setup

The API requires client certificate authentication. Use `MutualTLSService` to load certificates and create the SSL context:

```java
import org.isabel.apis.fiinterface.service.tls.MutualTLSService;

MutualTLSService tlsService = MutualTLSService.builder()
    .withPrivateKeyPath("/path/to/private-key.pem")    // PKCS#8 PEM format
    .withPublicKeyPath("/path/to/certificate.pem")     // X.509 PEM format  
    .withPassword("keystore-password")
    .build();

SSLContext sslContext = tlsService.loadKeys();
```

Certificate requirements:
- Private key in PKCS#8 PEM format
- Certificate chain in X.509 PEM format
- Password for keystore protection

## API Methods

- `getVops(String bankingFileID)` - Retrieve VOP data
- `getSignatures(String bankingFileID)` - Retrieve digital signatures
- `getJwks()` - Retrieve JSON Web Key Set
- `getBankingFile(String bankingFileID)` - Download banking file

## Error Handling

API errors throw `FIInterfaceAPIException`:

```java
try {
    Response<Vops> response = api.getVops("file-id");
} catch (FIInterfaceAPIException e) {
    e.getErrors().forEach(error -> {
        System.err.println("Code: " + error.code());
        System.err.println("Detail: " + error.detail());
    });
}
```

## Building

```bash
mvn clean compile
mvn clean package
```
