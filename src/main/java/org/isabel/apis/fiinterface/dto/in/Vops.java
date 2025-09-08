package org.isabel.apis.fiinterface.dto.in;

import java.util.List;

public record Vops(
        List<Vop> data,
        List<Error> errors
) implements BaseBody {

    @Override
    public List<Error> getErrors() {
        return errors;
    }

}
