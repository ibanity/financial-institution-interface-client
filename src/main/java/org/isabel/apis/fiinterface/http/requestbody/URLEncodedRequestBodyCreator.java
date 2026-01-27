package org.isabel.apis.fiinterface.http.requestbody;

import org.isabel.apis.fiinterface.http.MediaType;

import java.lang.reflect.Field;

public class URLEncodedRequestBodyCreator implements RequestBodyCreator {

    @Override
    public MediaType getMediaType() {
        return MediaType.URL_ENCODED;
    }

    @Override
    public String createBody(Object requestBody) {
        try {
            StringBuilder sb = new StringBuilder();
            Class<?> clazz = requestBody.getClass();

            for (Field field : clazz.getDeclaredFields()) {
                appendField(sb, field, requestBody);
            }

            return removeLastAmpersand(sb)
                    .toString();
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private void appendField(StringBuilder sb, Field field, Object requestBody)
            throws IllegalAccessException {
        field.setAccessible(true);

        sb
                .append(field.getName())
                .append("=")
                .append(field.get(requestBody))
                .append("&");
    }

    private StringBuilder removeLastAmpersand(StringBuilder sb) {
        if (!sb.isEmpty() && sb.charAt(sb.length() - 1) == '&') {
            sb.setLength(sb.length() - 1);
        }

        return sb;
    }

}
