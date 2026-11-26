package Ecom.Ecommerce.repository.profile;


import Ecom.Ecommerce.model.profile.Profile;

public interface ProfileRepo {
    void createProfile(Profile profile) throws Exception;
    Profile getProfileByUserId(Long userId);
    void updateProfile(Profile profile) throws Exception;
}
