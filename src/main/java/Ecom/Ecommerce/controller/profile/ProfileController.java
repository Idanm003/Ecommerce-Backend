package Ecom.Ecommerce.controller.profile;

import Ecom.Ecommerce.model.profile.Profile;
import Ecom.Ecommerce.model.profile.ProfileResponse;
import Ecom.Ecommerce.service.profile.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    @PutMapping(value = "/update")
    @CrossOrigin
    public ProfileResponse updateProfile(Principal principal, @RequestBody Profile profile) throws Exception {
        return profileService.updateProfile(principal.getName(), profile);
    }
}
