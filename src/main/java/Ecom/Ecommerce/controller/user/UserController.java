package Ecom.Ecommerce.controller.user;

import Ecom.Ecommerce.model.user.CustomerUserRequest;
import Ecom.Ecommerce.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping(value = "/api")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping(value = "/public/user/create")
    @ResponseStatus(HttpStatus.CREATED)
    @CrossOrigin
    public String createUser(@RequestBody CustomerUserRequest customerUserRequest) throws Exception {
        userService.createUser(customerUserRequest);
        return "User " + customerUserRequest.getUsername() + " created successfully";
    }

    @DeleteMapping(value = "/user/delete")
    @CrossOrigin
    public String deleteUser(Principal principal) throws Exception {
        userService.deleteUser(principal.getName());
        return "User " + principal.getName() + " and all of his data deleted successfully";
    }
}
