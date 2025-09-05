package org.isabel.apis.fiinterface.dto.in;

import java.util.List;

public record Vops(
        List<Vop> data,
        java.util.List<Error> errors
) implements BaseBody {

    @Override
    public List<Error> getErrors() {
        return errors;
    }

    public List<Vop> get() {
        return data;
    }

}
