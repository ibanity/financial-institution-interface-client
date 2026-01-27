package org.isabel.apis.fiinterface.service.integrity;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.isabel.apis.fiinterface.http.dto.Signable;
import org.isabel.apis.fiinterface.service.authorization.AuthorizationService.AuthorizationHeader;
import org.isabel.apis.fiinterface.service.tls.PrivateKeyService;

import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PSSParameterSpec;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.List;

public class SignatureServiceImpl implements SignatureService {

    private static final Logger LOGGER = LogManager.getLogger(SignatureService.class);
    private static final String SIGNATURE_ALGORITHM = "RSASSA-PSS";
    private static final String SIGNATURE_HEADER_ALGORITHM = "hs2019";
    private static final PSSParameterSpec PARAMETER_SPEC = new PSSParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA256,
            32,
            1);
    private static final String SIGNATURE_HEADER_TEMPLATE = """
            keyId="%s",created="%s",algorithm="%s",headers="%s",signature="%s"
            """.trim();
    private static final String MANDATORY_SIGNING_STRING_TEMPLATE = """
            (request-target): %s
            host: %s
            digest: %s
            (created): %s
            ibanity-idempotency-key: %s
            """.trim();
    private static final String AUTHORIZATION_SIGNING_STRING_TEMPLATE = "authorization: %s";
    private static final List<String> MANDATORY_HEADERS = List.of(
            "(request-target)",
            "host",
            "digest",
            "(created)",
            "ibanity-idempotency-key"
    );

    private final Clock clock;
    private final PrivateKey privateKey;
    private final String keyID;

    public SignatureServiceImpl(
            Clock clock,
            String signaturePrivateKeyPath,
            String keyID
    ) {
        this.clock = clock;
        this.keyID = keyID;

        LOGGER.debug("# Reading private key from: {}", signaturePrivateKeyPath);

        this.privateKey = PrivateKeyService.read(signaturePrivateKeyPath);
    }

    @Override
    public void sign(Signable signable, String digest) {
        LOGGER.debug("# Signing request with digest: {}", digest);

        long created = getTimestamp();

        String signature = signature(signable, digest, created);
        String signedHeaders = signedHeaders(signable);

        signable.setSignature(
                signatureHeader(signedHeaders, signature, created)
        );
    }

    private String requestTarget(Signable signable) {
        return signable
                .method()
                .toLowerCase()
                + " "
                + signable
                .uri()
                .getPath();
    }

    private Long getTimestamp() {
        return Instant
                .now(clock)
                .getEpochSecond();
    }

    private String signedHeaders(Signable signable) {
        StringBuilder sb = new StringBuilder();

        for (String header : MANDATORY_HEADERS) {
            sb
                    .append(header)
                    .append(" ");
        }

        signable
                .authorizationHeader()
                .ifPresent(authorization ->
                                   sb.append("authorization ")
                );

        return sb
                .toString()
                .trim();
    }

    private String signatureHeader(String signedHeaders, String signature, long created) {
        String signatureHeader = String.format(
                SIGNATURE_HEADER_TEMPLATE,
                keyID,
                created,
                SIGNATURE_HEADER_ALGORITHM,
                signedHeaders,
                signature
        );

        LOGGER.debug("# Signature header created: {}", signatureHeader);

        return signatureHeader;
    }

    private String signature(Signable signable, String digest, long created) {
        try {
            String signingString = signingString(
                    requestTarget(signable),
                    signable,
                    digest,
                    created
            );

            LOGGER.debug("# Creating signature with signing string: {}", signingString);

            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);

            signature.setParameter(PARAMETER_SPEC);
            signature.initSign(privateKey);
            signature.update(
                    signingString.getBytes()
            );

            byte[] signedData = signature.sign();

            return Base64
                    .getEncoder()
                    .encodeToString(signedData);
        } catch (InvalidKeyException | NoSuchAlgorithmException | SignatureException
                 | InvalidAlgorithmParameterException exception) {
            String errorMessage = "Error while trying to generate the signature of the request";
            throw new IllegalArgumentException(errorMessage, exception);
        }
    }

    private String signingString(
            String requestTarget,
            Signable signable,
            String digest,
            long created
    ) {
        String host = signable
                .uri()
                .getHost();

        StringBuilder sb = new StringBuilder();

        sb.append(
                String.format(
                        MANDATORY_SIGNING_STRING_TEMPLATE,
                        requestTarget,
                        host,
                        digest,
                        created,
                        signable.idempotencyKey()
                )
        );

        signable
                .authorizationHeader()
                .ifPresent(authorizationHeader ->
                                   addAuthorizationHeaderToSigningString(authorizationHeader, sb)
                );

        return sb.toString();
    }

    private void addAuthorizationHeaderToSigningString(
            AuthorizationHeader authorizationHeader,
            StringBuilder sb
    ) {
        sb
                .append("\n")
                .append(
                        String.format(
                                AUTHORIZATION_SIGNING_STRING_TEMPLATE,
                                authorizationHeader.value()
                        )
                );
    }

}
