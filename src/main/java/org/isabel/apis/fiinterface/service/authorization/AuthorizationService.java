package org.isabel.apis.fiinterface.service.authorization;

import org.isabel.apis.fiinterface.exception.FIInterfaceAPIException;

import java.io.IOException;
import java.net.URISyntaxException;

/**
 * Service interface for handling API authentication and authorization.
 * <p>
 * This interface defines the contract for authentication services that provide
 * authorization headers for API requests. Implementations are responsible for
 * managing authentication tokens, handling token refresh, and providing
 * properly formatted authorization headers for HTTP requests.
 * </p>
 * <p>
 * The service supports automatic token management including:
 * <ul>
 *   <li>Token acquisition and renewal</li>
 *   <li>Automatic refresh when tokens expire</li>
 *   <li>Authorization header formatting</li>
 *   <li>Error handling for authentication failures</li>
 * </ul>
 * </p>
 *
 * @author Kevin Strijbos
 * @since 1.0
 */
public interface AuthorizationService {

    /**
     * Retrieves an authorization header for API requests.
     * <p>
     * This method returns a properly formatted authorization header that can be
     * used in HTTP requests to authenticate with the API. If the current token
     * is expired or invalid, implementations should automatically refresh the
     * token before returning the header.
     * </p>
     *
     * @return authorization header containing the authentication credentials
     * @throws IOException              if an I/O error occurs during token retrieval
     * @throws InterruptedException     if the operation is interrupted
     * @throws URISyntaxException       if URI construction fails during token requests
     * @throws FIInterfaceAPIException  if the authentication service returns an error
     */
    AuthorizationHeader getAuthorizationHeader()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException;

    /**
     * Refreshes the authentication token.
     * <p>
     * This method forces a refresh of the current authentication token by
     * making a new request to the authentication server. This is typically
     * called when the current token has expired or is about to expire.
     * </p>
     *
     * @throws IOException              if an I/O error occurs during token refresh
     * @throws InterruptedException     if the operation is interrupted
     * @throws URISyntaxException       if URI construction fails during token requests
     * @throws FIInterfaceAPIException  if the authentication service returns an error
     */
    void refresh()
            throws IOException, InterruptedException, URISyntaxException, FIInterfaceAPIException;

    /**
     * Represents an HTTP authorization header with name and value.
     * <p>
     * This record encapsulates the authorization header information required
     * for HTTP requests. It contains both the header name (typically "Authorization")
     * and the header value (e.g., "Bearer token" or "Basic credentials").
     * </p>
     *
     * @param name  the name of the authorization header
     * @param value the value of the authorization header
     */
    record AuthorizationHeader(String name, String value) {}

}
