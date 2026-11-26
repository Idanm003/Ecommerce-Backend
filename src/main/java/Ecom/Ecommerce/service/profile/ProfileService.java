package Ecom.Ecommerce.service.profile;

import Ecom.Ecommerce.model.profile.Profile;
import Ecom.Ecommerce.model.profile.ProfileResponse;

public interface ProfileService {
    ProfileResponse getProfile(String username);
    Profile getProfileByUserId(Long userId);
    ProfileResponse updateProfile(String username, Profile profile) throws Exception;
}
