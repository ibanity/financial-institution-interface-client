package org.isabel.apis.fiinterface.http.responsebody;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpResponse.BodyHandler;
import java.net.http.HttpResponse.BodySubscriber;
import java.net.http.HttpResponse.BodySubscribers;
import java.net.http.HttpResponse.ResponseInfo;
import java.nio.charset.StandardCharsets;

import static java.util.Objects.nonNull;

public class JSONBodyHandler<T> implements BodyHandler<T> {

    private final Class<T> clazz;
    private final ObjectMapper objectMapper;

    public JSONBodyHandler(Class<T> clazz, ObjectMapper objectMapper) {
        this.clazz = clazz;
        this.objectMapper = objectMapper;
    }

    @Override
    public BodySubscriber<T> apply(ResponseInfo responseInfo) {
        BodySubscriber<String> upstream = BodySubscribers.ofString(StandardCharsets.UTF_8);

        return BodySubscribers.mapping(
                upstream,
                (String body) -> {
                    try {
                        if (nonNull(body) && !body.isEmpty()) {
                            return objectMapper.readValue(body, clazz);
                        } else {
                            return null;

                        }
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });
    }

}
