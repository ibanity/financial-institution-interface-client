package org.isabel.apis.fiinterface.service.uri;

import java.net.URI;
import java.net.URISyntaxException;

public interface URIService {

    public URI getVopURI(String bankingFileID)
            throws URISyntaxException;

    public URI getSignaturesURI(String bankingFileID)
            throws URISyntaxException;

    public URI getBankingFileURI(String bankingFileID)
            throws URISyntaxException;

    public URI getJwksURI()
            throws URISyntaxException;

    public URI createTokenURI()
            throws URISyntaxException;

    public URI createInstantPaymentURI()
            throws URISyntaxException;

}
