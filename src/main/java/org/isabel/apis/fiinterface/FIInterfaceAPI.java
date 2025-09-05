package org.isabel.apis.fiinterface;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.isabel.apis.fiinterface.dto.in.*;
import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.dto.GETRequest;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService;
import org.isabel.apis.fiinterface.service.uri.URIService;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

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

    public static Builder builder() {return new Builder();}

    public Response<Vops> getVops(String bankingFileID)
            throws URISyntaxException, IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Fetching vop with ID {}", bankingFileID);

        GETRequest<Vops> request = GETRequest
                .<Vops>builder()
                .withUri(
                        uriService.getVopURI(bankingFileID)
                )
                .withResponseType(Vops.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .build();

        return httpClient.get(request);
    }

    public Response<Signatures> getSignatures(String bankingFileID)
            throws URISyntaxException, IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Fetching signatures with ID {}", bankingFileID);

        GETRequest<Signatures> request = GETRequest
                .<Signatures>builder()
                .withUri(
                        uriService.getSignaturesURI(bankingFileID)
                )
                .withResponseType(Signatures.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .build();

        return httpClient.get(request);
    }

    public Response<Jwks> getJwks()
            throws URISyntaxException, IOException, InterruptedException, FIInterfaceAPIException {
        LOGGER.debug("# Fetching JWKS");

        GETRequest<Jwks> request = GETRequest
                .<Jwks>builder()
                .withUri(
                        uriService.getJwksURI()
                )
                .withResponseType(Jwks.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .build();

        return httpClient.get(request);
    }

    public Response<File> getBankingFile(String bankingFileID)
            throws URISyntaxException, FIInterfaceAPIException, IOException, InterruptedException {
        LOGGER.debug("# Fetching banking file with ID {}", bankingFileID);

        GETRequest<File> request = GETRequest
                .<File>builder()
                .withUri(
                        uriService.getBankingFileURI(bankingFileID)
                )
                .withResponseType(File.class)
                .withAuthorizationHeader(
                        authorizationService.getAuthorizationHeader()
                )
                .build();

        return httpClient.download(request);
    }

    public static class Builder {
        private final APIDefaults apiDefaults;

        private String baseUrl;
        private String clientID;
        private String clientSecret;

        private AuthorizationService authorizationService;
        private URIService uriService;
        private FIInterfaceHTTPClient httpClient;
        private SSLContext sslContext;

        public Builder() {
            this.apiDefaults = new APIDefaults();
        }

        public Builder withClientID(String clientID) {
            this.clientID = clientID;
            return this;
        }

        public Builder withClientSecret(String clientSecret) {
            this.clientSecret = clientSecret;
            return this;
        }

        public Builder withBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder withAuthorizationService(AuthorizationService authorizationService) {
            this.authorizationService = authorizationService;
            return this;
        }

        public Builder withUriService(URIService uriService) {
            this.uriService = uriService;
            return this;
        }

        public Builder withHttpClient(FIInterfaceHTTPClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        public Builder withSSLContext(SSLContext sslContext) {
            this.sslContext = sslContext;
            return this;
        }

        public FIInterfaceAPI build()
                throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException {
            requireNonNull(this.baseUrl, "Base URL must be configured");
            requireNonNull(this.clientID, "Client ID must be configured");
            requireNonNull(this.clientSecret, "Client Secret must be configured");
            requireNonNull(this.sslContext, "SSL Context must be configured");

            return new FIInterfaceAPI(
                    uriService(),
                    httpClient(),
                    authorizationService()
            );
        }

        private URIService uriService() {
            return Optional
                    .ofNullable(this.uriService)
                    .orElse(
                            apiDefaults.defaultURIService(baseUrl)
                    );
        }

        private FIInterfaceHTTPClient httpClient() {
            return Optional
                    .ofNullable(httpClient)
                    .orElse(
                            apiDefaults.defaultFIInterfaceHTTPClient(sslContext)
                    );
        }

        private AuthorizationService authorizationService()
                throws IOException, InterruptedException, URISyntaxException {
            return Optional
                    .ofNullable(authorizationService)
                    .orElse(
                            apiDefaults.defaultAuthorizationService(
                                    baseUrl,
                                    clientID,
                                    clientSecret,
                                    sslContext
                            )
                    );
        }
    }

}
