package Ecom.Ecommerce.service.profile;

import Ecom.Ecommerce.exceptions.NotFoundException;
import Ecom.Ecommerce.model.profile.Profile;
import Ecom.Ecommerce.model.profile.ProfileResponse;
import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.repository.profile.ProfileRepo;
import Ecom.Ecommerce.service.user.UserService;
import Ecom.Ecommerce.utils.EmailUtil;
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

    @Override
    public ProfileResponse updateProfile(String username, Profile profile) throws Exception {
        validateProfile(profile);

        CustomerUser customerUser = userService.getExistingUser(username);
        this.getProfileByUserId(customerUser.getId());

        profile.setUserId(customerUser.getId());
        profileRepo.updateProfile(profile);

        return this.getProfile(username);
    }

    private void validateProfile(Profile profile) throws Exception {
        if (isEmpty(profile.getFirstName()) || isEmpty(profile.getLastName())) {
            throw new Exception("First name and last name are required");
        }
        if (!EmailUtil.isValidEmail(profile.getEmail())) {
            throw new Exception("A valid email is required");
        }
        if (isEmpty(profile.getPhone())) {
            throw new Exception("Phone is required");
        }
        if (isEmpty(profile.getCountry()) || isEmpty(profile.getCity())) {
            throw new Exception("Country and city are required");
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
