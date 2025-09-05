package org.isabel.apis.fiinterface.service.authorization;

import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;

import java.io.IOException;
import java.net.URISyntaxException;

public interface AuthorizationService {

    AuthorizationHeader getAuthorizationHeader()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException;

    void refresh()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException;

    record AuthorizationHeader(String name, String value) {}

}
