package org.isabel.apis.fiinterface.http.requestbody;

import org.isabel.apis.fiinterface.http.MediaType;

public interface RequestBodyCreator {

    MediaType getMediaType();

    String createBody(Object requestBody);

}
