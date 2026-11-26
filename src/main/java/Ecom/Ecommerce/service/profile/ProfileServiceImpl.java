package Ecom.Ecommerce.service.profile;

import Ecom.Ecommerce.exceptions.NotFoundException;
import Ecom.Ecommerce.model.profile.Profile;
import Ecom.Ecommerce.model.profile.ProfileResponse;
import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.repository.profile.ProfileRepo;
import Ecom.Ecommerce.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private UserService userService;

    @Autowired
    private ProfileRepo profileRepo;

    @Override
    public ProfileResponse getProfile(String username) {
        CustomerUser customerUser = userService.getExistingUser(username);
        Profile profile = this.getProfileByUserId(customerUser.getId());

        return new ProfileResponse(
                customerUser.getUsername(),
                profile
        );
    }

    @Override
    public Profile getProfileByUserId(Long userId) {
        Profile profile = profileRepo.getProfileByUserId(userId);
        if (profile == null) {
            throw new NotFoundException("Profile of user " + userId + " not found");
        }
        return profile;
    }
}
