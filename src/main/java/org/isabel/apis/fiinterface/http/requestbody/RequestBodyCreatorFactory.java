package org.isabel.apis.fiinterface.http.requestbody;

import java.util.List;

public class RequestBodyCreatorFactory {

    private final List<RequestBodyCreator> requestBodyCreators;

    public RequestBodyCreatorFactory(List<RequestBodyCreator> requestBodyCreators) {
        this.requestBodyCreators = requestBodyCreators;
    }

    public RequestBodyCreator getRequestBodyCreator(MediaType mediaType) {
        return requestBodyCreators
                .stream()
                .filter(creator -> creator.getMediaType() == mediaType)
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException("Unknown media type: " + mediaType)
                );
    }

}
