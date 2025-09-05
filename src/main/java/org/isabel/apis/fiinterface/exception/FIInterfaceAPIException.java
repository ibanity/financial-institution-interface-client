package org.isabel.apis.fiinterface.exception;

import org.isabel.apis.fiinterface.dto.in.Error;

import java.util.Collection;
import java.util.List;

public class FIInterfaceAPIException extends Exception {

    private final List<Error> errors;

    public FIInterfaceAPIException(List<Error> errors) {
        super(
                errorsToString(errors)
        );

        this.errors = List.copyOf(errors);
    }

    private static String errorsToString(List<Error> errors) {
        StringBuilder sb = new StringBuilder("Errors found!");

        errors.forEach(error -> sb
                .append("\n")
                .append(error.toString())
        );

        return sb.toString();
    }

    public Collection<Error> getErrors() {
        return this.errors;
    }
}
