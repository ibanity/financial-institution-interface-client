package org.isabel.apis.fiinterface.http.requestbody;

public enum MediaType {
    URL_ENCODED("application/x-www-form-urlencoded");

    private final String contentTypeHeaderValue;

    MediaType(String contentTypeHeaderValue) {
        this.contentTypeHeaderValue = contentTypeHeaderValue;
    }

    public String getContentTypeHeaderValue() {
        return contentTypeHeaderValue;
    }
}
