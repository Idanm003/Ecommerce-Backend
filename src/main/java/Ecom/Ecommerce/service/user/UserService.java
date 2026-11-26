package Ecom.Ecommerce.service.user;

import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.model.user.CustomerUserRequest;

public interface UserService {
    void createUser(CustomerUserRequest customerUserRequest) throws Exception;
    CustomerUser findUserByUsername(String username);
    CustomerUser getExistingUser(String username);
    void deleteUser(String username) throws Exception;
}
