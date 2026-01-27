package org.isabel.apis.fiinterface.service.uri;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.URISyntaxException;

import static java.util.Objects.requireNonNull;

public class URIServiceImpl implements URIService {

    private static final Logger LOGGER = LogManager.getLogger(URIService.class);

    private final String baseURL;

    public URIServiceImpl(String baseURL) {
        requireNonNull(baseURL, "Base URL is null");

        LOGGER.info("# Base URL set to: {}", baseURL);

        this.baseURL = baseURL;
    }

    @Override
    public URI getVopURI(String bankingFileID)
            throws URISyntaxException {
        requireNonNull(bankingFileID, "Banking file ID is null");

        return new URI(baseURL)
                .resolve(
                        Endpoints.GET_VOP.replace(bankingFileID)
                );
    }

    @Override
    public URI getSignaturesURI(String bankingFileID)
            throws URISyntaxException {
        requireNonNull(bankingFileID, "Banking file ID is null");

        return new URI(baseURL)
                .resolve(
                        Endpoints.GET_SIGNATURES.replace(bankingFileID)
                );
    }

    @Override
    public URI getBankingFileURI(String bankingFileID)
            throws URISyntaxException {
        requireNonNull(bankingFileID, "Banking file ID is null");

        return new URI(baseURL)
                .resolve(
                        Endpoints.GET_CONTENT.replace(bankingFileID)
                );
    }

    @Override
    public URI createPaymentStatusReportURI(String bankingFileID)
            throws URISyntaxException {
        requireNonNull(bankingFileID, "Banking file ID is null");

        return new URI(baseURL)
                .resolve(
                        Endpoints.CREATE_PAYMENT_STATUS_REPORT.replace(bankingFileID)
                );
    }

    @Override
    public URI getJwksURI()
            throws URISyntaxException {
        return new URI(baseURL)
                .resolve(Endpoints.GET_JWKS.get()
                );
    }

    @Override
    public URI createTokenURI()
            throws URISyntaxException {
        return new URI(baseURL)
                .resolve(Endpoints.CREATE_TOKEN.get()
                );
    }

}
