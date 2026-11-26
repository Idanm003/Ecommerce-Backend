package Ecom.Ecommerce.service.authentication;


import Ecom.Ecommerce.security.model.AuthenticationRequest;
import Ecom.Ecommerce.security.model.AuthenticationResponse;

public interface AuthenticationService {
    AuthenticationResponse createAuthenticationToken(AuthenticationRequest authenticationRequest) throws Exception;
}
