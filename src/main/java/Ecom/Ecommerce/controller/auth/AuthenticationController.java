package Ecom.Ecommerce.controller.auth;


import Ecom.Ecommerce.security.model.AuthenticationRequest;
import Ecom.Ecommerce.security.model.AuthenticationResponse;
import Ecom.Ecommerce.service.authentication.AuthenticationService;
import Ecom.Ecommerce.utils.CookieUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/public")
public class AuthenticationController {

    @Autowired
    private AuthenticationService authenticationService;

    @PostMapping(value = "/authenticate")
    @CrossOrigin
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthenticationRequest authenticationRequest, HttpServletResponse response) {
        try {
            AuthenticationResponse authenticationResponse = authenticationService.createAuthenticationToken(authenticationRequest);
            CookieUtil.addJwtCookie(response, authenticationResponse.getJwt());
            return ResponseEntity.ok(authenticationResponse);
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Incorrect username or password");
        }
    }

    @PostMapping(value = "/logout")
    @CrossOrigin
    public String logout(HttpServletResponse response) {
        CookieUtil.deleteJwtCookie(response);
        return "Logout successful";
    }
}
