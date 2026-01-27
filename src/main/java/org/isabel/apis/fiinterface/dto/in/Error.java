package org.isabel.apis.fiinterface.dto.in;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.Optional;

public class Error {

    private String code;
    @JsonAlias({"detail", "title"})
    private String detail;
    private Meta meta;

    public String code() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String detail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public Optional<Meta> meta() {
        return Optional.ofNullable(meta);
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }
}
