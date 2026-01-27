package org.isabel.apis.fiinterface.http;

public enum MediaType {
    URL_ENCODED("application/x-www-form-urlencoded"),
    JSON("application/json"),
    JSON_API("application/vnd.api+json"),
    WILDCARD("*/*");

    private final String mime;

    MediaType(String mime) {
        this.mime = mime;
    }

    public String mime() {
        return mime;
    }
}
