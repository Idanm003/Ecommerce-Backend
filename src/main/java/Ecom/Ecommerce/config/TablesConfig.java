package Ecom.Ecommerce.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(value = "shop.tables")
public class TablesConfig {
    private String users;
    private String profiles;
    private String items;
    private String favorites;
    private String orders;
    private String orderItems;

    public TablesConfig(String users, String profiles, String items, String favorites, String orders, String orderItems) {
        this.users = users;
        this.profiles = profiles;
        this.items = items;
        this.favorites = favorites;
        this.orders = orders;
        this.orderItems = orderItems;
    }

    public String getUsers() {
        return this.users;
    }
    public String getProfiles() {
        return this.profiles;
    }
    public String getItems() {
        return this.items;
    }
    public String getFavorites() {
        return this.favorites;
    }
    public String getOrders() {
        return this.orders;
    }
    public String getOrderItems() {
        return this.orderItems;
    }
}
