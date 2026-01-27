package org.isabel.apis.fiinterface.service.uri;

public enum Endpoints {
    GET_VOP("/fi-interface/bankingfiles/{bankingFileID}/vop"),
    GET_SIGNATURES("/fi-interface/bankingfiles/{bankingFileID}/signatures"),
    GET_CONTENT("/fi-interface/bankingfiles/{bankingFileID}/content"),
    CREATE_PAYMENT_STATUS_REPORT("/fi-interface/bankingfiles/{bankingFileID}/reports"),
    GET_JWKS("/fi-interface/.well-known/jwks.json"),
    CREATE_TOKEN("/fi-interface/oauth2/token");

    private final String endpoint;

    Endpoints(String endpoint) {
        this.endpoint = endpoint;
    }

    public String get() {
        return endpoint;
    }

    public String replace(String bankingFileID) {
        return endpoint.replace("{bankingFileID}", bankingFileID);
    }
}
