package Ecom.Ecommerce.service.user;

import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.model.user.CustomerUserRequest;
import Ecom.Ecommerce.model.user.CustomerUserUpdateRequest;

public interface UserService {
    void createUser(CustomerUserRequest customerUserRequest) throws Exception;
    CustomerUser findUserByUsername(String username);
    CustomerUser getExistingUser(String username);
    void updateUser(String username, CustomerUserUpdateRequest customerUserUpdateRequest) throws Exception;
    void deleteUser(String username) throws Exception;
}
