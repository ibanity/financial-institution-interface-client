package org.isabel.apis.fiinterface.dto.in;

import java.util.List;

public record InstantPayment(
        List<Error> errors
) implements BaseBody {

    @Override
    public List<Error> getErrors() {
        return errors;
    }
}
