package org.isabel.apis.fiinterface.exception;

import org.isabel.apis.fiinterface.dto.in.Error;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class FIInterfaceAPIException extends Exception {

    private final List<Error> errors;
    private final int statusCode;

    public FIInterfaceAPIException(int statusCode) {
        this(statusCode, Collections.emptyList());
    }

    public FIInterfaceAPIException(int statusCode, List<Error> errors) {
        super("API errors found!");

        this.statusCode = statusCode;
        this.errors = errors;
    }

    public int getStatusCode() {
        return this.statusCode;
    }

    public Collection<Error> getErrors() {
        return this.errors;
    }
}
