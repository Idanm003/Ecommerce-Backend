package Ecom.Ecommerce.service.user;

import Ecom.Ecommerce.exceptions.NotFoundException;
import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.model.user.CustomerUserRequest;
import Ecom.Ecommerce.model.user.CustomerUserUpdateRequest;
import Ecom.Ecommerce.repository.profile.ProfileRepo;
import Ecom.Ecommerce.repository.user.UserRepo;
import Ecom.Ecommerce.utils.EmailUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ProfileRepo profileRepo;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(CustomerUserRequest customerUserRequest) throws Exception {
        validateUserRequest(customerUserRequest);

        CustomerUser existingUser = this.findUserByUsername(customerUserRequest.getUsername());
        if (existingUser != null) {
            throw new Exception("Username " + customerUserRequest.getUsername() + " is taken");
        }

        Long userId = userRepo.createUser(customerUserRequest.toCustomerUser());
        profileRepo.createProfile(customerUserRequest.toProfile(userId));
    }

    @Override
    public CustomerUser findUserByUsername(String username) {
        return userRepo.findUserByUsername(username);
    }

    @Override
    public CustomerUser getExistingUser(String username) {
        CustomerUser customerUser = this.findUserByUsername(username);
        if (customerUser == null) {
            throw new NotFoundException("User " + username + " not found");
        }
        return customerUser;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(String username, CustomerUserUpdateRequest customerUserUpdateRequest) throws Exception {
        if (isEmpty(customerUserUpdateRequest.getUsername()) || isEmpty(customerUserUpdateRequest.getPassword())) {
            throw new Exception("Username and password are required");
        }

        CustomerUser customerUser = this.getExistingUser(username);

        if (!customerUser.getUsername().equals(customerUserUpdateRequest.getUsername())) {
            CustomerUser existingUser = this.findUserByUsername(customerUserUpdateRequest.getUsername());
            if (existingUser != null) {
                throw new Exception("Username " + customerUserUpdateRequest.getUsername() + " is taken");
            }
        }

        customerUser.setUsername(customerUserUpdateRequest.getUsername());
        customerUser.setPassword(customerUserUpdateRequest.getPassword());
        userRepo.updateUser(customerUser);
    }

    @Override
    public void deleteUser(String username) throws Exception {
        CustomerUser customerUser = this.getExistingUser(username);
        userRepo.deleteUserById(customerUser.getId());
    }

    private void validateUserRequest(CustomerUserRequest request) throws Exception {
        if (isEmpty(request.getUsername()) || isEmpty(request.getPassword())) {
            throw new Exception("Username and password are required");
        }
        if (isEmpty(request.getFirstName()) || isEmpty(request.getLastName())) {
            throw new Exception("First name and last name are required");
        }
        if (!EmailUtil.isValidEmail(request.getEmail())) {
            throw new Exception("A valid email is required");
        }
        if (isEmpty(request.getPhone())) {
            throw new Exception("Phone is required");
        }
        if (isEmpty(request.getCountry()) || isEmpty(request.getCity())) {
            throw new Exception("Country and city are required");
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
