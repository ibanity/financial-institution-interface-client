package org.isabel.apis.fiinterface.http.dto;

import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;

import java.net.URI;
import java.util.Optional;

public interface Signable {

    String method();

    URI uri();

    Optional<AuthorizationHeader> authorizationHeader();

    String idempotencyKey();

    String signature();

    void setSignature(String signature);

    boolean toSign();

}
