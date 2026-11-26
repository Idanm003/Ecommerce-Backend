package Ecom.Ecommerce.service.favourite;

import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.model.user.CustomerUser;
import Ecom.Ecommerce.repository.favourite.FavoriteRepo;
import Ecom.Ecommerce.service.item.ItemService;
import Ecom.Ecommerce.service.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteRepo favoriteRepo;

    @Autowired
    private UserService userService;

    @Autowired
    private ItemService itemService;

    @Override
    public List<Item> getFavoriteItems(String username) {
        CustomerUser customerUser = userService.getExistingUser(username);
        return favoriteRepo.getFavoriteItemsByUserId(customerUser.getId());
    }

    @Override
    public void addFavorite(String username, Integer itemId) throws Exception {
        CustomerUser customerUser = userService.getExistingUser(username);
        itemService.getItemById(itemId);

        if (favoriteRepo.isItemInFavorites(customerUser.getId(), itemId)) {
            throw new Exception("Item " + itemId + " is already in your favorites");
        }

        favoriteRepo.addFavorite(customerUser.getId(), itemId);
    }

    @Override
    public void removeFavorite(String username, Integer itemId) throws Exception {
        CustomerUser customerUser = userService.getExistingUser(username);

        if (!favoriteRepo.isItemInFavorites(customerUser.getId(), itemId)) {
            throw new Exception("Item " + itemId + " is not in your favorites");
        }

        favoriteRepo.removeFavorite(customerUser.getId(), itemId);
    }
}
