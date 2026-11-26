package Ecom.Ecommerce.controller.profile;

import Ecom.Ecommerce.model.profile.ProfileResponse;
import Ecom.Ecommerce.service.profile.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping(value = "/api/profile")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GetMapping
    @CrossOrigin
    public ProfileResponse getProfile(Principal principal) {
        return profileService.getProfile(principal.getName());
    }
}