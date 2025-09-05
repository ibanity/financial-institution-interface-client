package org.isabel.apis.fiinterface.http.requestbody;

public interface RequestBodyCreator {

    public MediaType getMediaType();

    public String createBody(Object requestBody);

}
