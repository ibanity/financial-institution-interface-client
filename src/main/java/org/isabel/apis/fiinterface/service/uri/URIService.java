package org.isabel.apis.fiinterface.service.uri;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Service interface for constructing URIs for FI Interface API endpoints.
 * <p>
 * This service provides methods to construct properly formatted URIs for various
 * API endpoints including VOP (Verification of Payee), signatures, banking files,
 * JWKS (JSON Web Key Set), token creation, and instant payments.
 * </p>
 * <p>
 * Implementations of this interface are responsible for:
 * <ul>
 * <li>Managing the base URL configuration</li>
 * <li>Constructing endpoint-specific paths</li>
 * <li>Handling URL encoding and parameter formatting</li>
 * <li>Ensuring URI compliance with API specifications</li>
 * </ul>
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public interface URIService {

        /**
         * Constructs a URI for retrieving VOP (Verification of Payee) data.
         *
         * @param bankingFileID
         *        the unique identifier of the banking file
         * @return URI for the VOP endpoint
         * @throws URISyntaxException
         *         if URI construction fails due to invalid syntax
         */
        public URI getVopURI(String bankingFileID)
                        throws URISyntaxException;

        /**
         * Constructs a URI for retrieving digital signatures for a banking file.
         *
         * @param bankingFileID
         *        the unique identifier of the banking file
         * @return URI for the signatures endpoint
         * @throws URISyntaxException
         *         if URI construction fails due to invalid syntax
         */
        public URI getSignaturesURI(String bankingFileID)
                        throws URISyntaxException;

        /**
         * Constructs a URI for downloading a banking file.
         *
         * @param bankingFileID
         *        the unique identifier of the banking file
         * @return URI for the banking file download endpoint
         * @throws URISyntaxException
         *         if URI construction fails due to invalid syntax
         */
        public URI getBankingFileURI(String bankingFileID)
                        throws URISyntaxException;

        /**
         * Constructs a URI for creating payment status reports.
         *
         * @param bankingFileID
         *        the unique identifier of the banking file
         * @return URI for the payment status report creation endpoint
         * @throws URISyntaxException
         *         if URI construction fails due to invalid syntax
         */
        public URI createPaymentStatusReportURI(String bankingFileID)
                        throws URISyntaxException;

        /**
         * Constructs a URI for retrieving the JSON Web Key Set (JWKS).
         *
         * @return URI for the JWKS endpoint
         * @throws URISyntaxException
         *         if URI construction fails due to invalid syntax
         */
        public URI getJwksURI()
                        throws URISyntaxException;

        /**
         * Constructs a URI for the OAuth 2.0 token creation endpoint.
         *
         * @return URI for the token creation endpoint
         * @throws URISyntaxException
         *         if URI construction fails due to invalid syntax
         */
        public URI createTokenURI()
                        throws URISyntaxException;

}
