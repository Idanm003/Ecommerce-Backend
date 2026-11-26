package Ecom.Ecommerce.service.favourite;

import Ecom.Ecommerce.model.item.Item;

import java.util.List;

public interface FavoriteService {
    List<Item> getFavoriteItems(String username);
    void addFavorite(String username, Integer itemId) throws Exception;
    void removeFavorite(String username, Integer itemId) throws Exception;
}
