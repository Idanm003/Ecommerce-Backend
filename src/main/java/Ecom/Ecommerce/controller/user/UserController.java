package Ecom.Ecommerce.controller.user;

import Ecom.Ecommerce.model.user.CustomerUserRequest;
import Ecom.Ecommerce.model.user.CustomerUserUpdateRequest;
import Ecom.Ecommerce.security.model.AuthenticationRequest;
import Ecom.Ecommerce.security.model.AuthenticationResponse;
import Ecom.Ecommerce.service.authentication.AuthenticationService;
import Ecom.Ecommerce.service.user.UserService;
import Ecom.Ecommerce.utils.CookieUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping(value = "/api")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationService authenticationService;

    @PostMapping(value = "/public/user/create")
    @ResponseStatus(HttpStatus.CREATED)
    @CrossOrigin
    public String createUser(@RequestBody CustomerUserRequest customerUserRequest) throws Exception {
        userService.createUser(customerUserRequest);
        return "User " + customerUserRequest.getUsername() + " created successfully";
    }

    @PutMapping(value = "/user/update")
    @CrossOrigin
    public AuthenticationResponse updateUser(Principal principal, @RequestBody CustomerUserUpdateRequest customerUserUpdateRequest, HttpServletResponse response) throws Exception {
        userService.updateUser(principal.getName(), customerUserUpdateRequest);
        AuthenticationResponse authenticationResponse = authenticationService.createAuthenticationToken(
                new AuthenticationRequest(customerUserUpdateRequest.getUsername(), customerUserUpdateRequest.getPassword())
        );
        CookieUtil.addJwtCookie(response, authenticationResponse.getJwt());
        return authenticationResponse;
    }

    @DeleteMapping(value = "/user/delete")
    @CrossOrigin
    public String deleteUser(Principal principal, HttpServletResponse response) throws Exception {
        userService.deleteUser(principal.getName());
        CookieUtil.deleteJwtCookie(response);
        return "User " + principal.getName() + " and all of his data deleted successfully";
    }
}
