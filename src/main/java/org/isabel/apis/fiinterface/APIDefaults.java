package org.isabel.apis.fiinterface;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.isabel.apis.fiinterface.http.FIInterfaceHTTPClient;
import org.isabel.apis.fiinterface.http.requestbody.RequestBodyCreatorFactory;
import org.isabel.apis.fiinterface.http.requestbody.URLEncodedRequestBodyCreator;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService;
import org.isabel.apis.fiinterface.service.authorization.BearerTokenService;
import org.isabel.apis.fiinterface.service.uri.URIService;
import org.isabel.apis.fiinterface.service.uri.URIServiceImpl;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static java.util.Objects.isNull;

public class APIDefaults {

    private static final String DEFAULT_SCOPE = "psp.instant_payment_api";

    private FIInterfaceHTTPClient defaultFIInterfaceHTTPClient;
    private ObjectMapper defaultBodyMapper;
    private AuthorizationService defaultAuthorizationService;
    private URIService defaultURIService;
    private RequestBodyCreatorFactory defaultRequestBodyCreatorFactory;
    private Duration defaultConnectTimeout;
    private Executor defaultThreadPool;

    public URIService defaultURIService(String baseURL) {
        if (isNull(this.defaultURIService)) {
            this.defaultURIService = new URIServiceImpl(baseURL);
        }

        return this.defaultURIService;
    }

    public FIInterfaceHTTPClient defaultFIInterfaceHTTPClient(SSLContext sslContext) {
        if (isNull(this.defaultFIInterfaceHTTPClient)) {
            this.defaultFIInterfaceHTTPClient =
                    FIInterfaceHTTPClient
                            .builder()
                            .withRequestBodyCreatorFactory(
                                    defaultRequestBodyCreatorFactory()
                            )
                            .withConnectTimeout(
                                    defaultConnectTimeout()
                            )
                            .withThreadPool(
                                    defaultThreadPool()
                            )
                            .withObjectMapper(
                                    defaultBodyMapper()
                            )
                            .withSSLContext(sslContext)
                            .build();
        }

        return this.defaultFIInterfaceHTTPClient;

    }

    public RequestBodyCreatorFactory defaultRequestBodyCreatorFactory() {
        if (isNull(this.defaultRequestBodyCreatorFactory)) {
            this.defaultRequestBodyCreatorFactory = new RequestBodyCreatorFactory(
                    List.of(
                            new URLEncodedRequestBodyCreator()
                    )
            );
        }

        return this.defaultRequestBodyCreatorFactory;
    }

    public ObjectMapper defaultBodyMapper() {
        if (isNull(this.defaultBodyMapper)) {
            this.defaultBodyMapper =
                    JsonMapper
                            .builder()
                            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                            .addModule(new JavaTimeModule())
                            .build();
        }

        return this.defaultBodyMapper;
    }

    public AuthorizationService defaultAuthorizationService(
            String baseUrl,
            String clientID,
            String clientSecret,
            SSLContext sslContext
    )
            throws IOException, InterruptedException, URISyntaxException {
        if (isNull(this.defaultAuthorizationService)) {
            this.defaultAuthorizationService =
                    BearerTokenService
                            .builder()
                            .withUriService(
                                    defaultURIService(baseUrl)
                            )
                            .withFiInterfaceHTTPClient(
                                    defaultFIInterfaceHTTPClient(sslContext)
                            )
                            .withClientID(clientID)
                            .withClientSecret(clientSecret)
                            .withScope(
                                    defaultScope()
                            )
                            .build();
        }

        return this.defaultAuthorizationService;
    }

    public String defaultScope() {
        return DEFAULT_SCOPE;
    }

    public Duration defaultConnectTimeout() {
        if (isNull(this.defaultConnectTimeout)) {
            this.defaultConnectTimeout = Duration.ofSeconds(30);
        }

        return this.defaultConnectTimeout;
    }

    public Executor defaultThreadPool() {
        if (isNull(this.defaultThreadPool)) {
            this.defaultThreadPool = Executors.newFixedThreadPool(10);
        }

        return this.defaultThreadPool;
    }

}
