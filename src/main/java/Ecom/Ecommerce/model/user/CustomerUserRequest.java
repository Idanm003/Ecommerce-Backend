package Ecom.Ecommerce.model.user;


import Ecom.Ecommerce.model.profile.Profile;

public class CustomerUserRequest {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String country;
    private String city;

    public CustomerUserRequest(String username, String password, String firstName, String lastName,
                               String email, String phone, String country, String city) {
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.country = country;
        this.city = city;
    }

    public String getUsername() {
        return this.username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return this.password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return this.firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return this.lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return this.email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return this.phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCountry() {
        return this.country;
    }
    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return this.city;
    }
    public void setCity(String city) {
        this.city = city;
    }

    public CustomerUser toCustomerUser() {
        return new CustomerUser(
                null,
                this.getUsername(),
                this.getPassword(),
                UserRole.USER.name()
        );
    }

    public Profile toProfile(Long userId) {
        return new Profile(
                userId,
                this.getFirstName(),
                this.getLastName(),
                this.getEmail(),
                this.getPhone(),
                this.getCountry(),
                this.getCity()
        );
    }
}
