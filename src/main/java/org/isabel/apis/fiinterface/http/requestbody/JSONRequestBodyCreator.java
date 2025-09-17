package org.isabel.apis.fiinterface.http.requestbody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.isabel.apis.fiinterface.http.MediaType;

import java.io.UncheckedIOException;

public class JSONRequestBodyCreator implements RequestBodyCreator {

    private final ObjectMapper objectMapper;

    public JSONRequestBodyCreator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public MediaType getMediaType() {
        return MediaType.JSON_API;
    }

    @Override
    public String createBody(Object requestBody) {
        try {
            return objectMapper.writeValueAsString(requestBody);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException(e);
        }
    }
}
