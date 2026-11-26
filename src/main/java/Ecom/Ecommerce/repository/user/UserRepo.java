package Ecom.Ecommerce.repository.user;


import Ecom.Ecommerce.model.user.CustomerUser;

public interface UserRepo {
    Long createUser(CustomerUser customerUser) throws Exception;
    CustomerUser findUserByUsername(String username);
    void updateUser(CustomerUser customerUser) throws Exception;
    void deleteUserById(Long id) throws Exception;
}
