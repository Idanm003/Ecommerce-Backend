package Ecom.Ecommerce.repository.favourite;

import Ecom.Ecommerce.model.item.Item;

import java.util.List;

public interface FavoriteRepo {
    List<Item> getFavoriteItemsByUserId(Long userId);
    boolean isItemInFavorites(Long userId, Integer itemId);
    void addFavorite(Long userId, Integer itemId) throws Exception;
    void removeFavorite(Long userId, Integer itemId) throws Exception;
}
