package Ecom.Ecommerce.controller.favourite;

import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.service.favourite.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping(value = "/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping(value = "/all")
    @CrossOrigin
    public List<Item> getFavoriteItems(Principal principal) {
        return favoriteService.getFavoriteItems(principal.getName());
    }

    @PostMapping(value = "/add/{itemId}")
    @ResponseStatus(HttpStatus.CREATED)
    @CrossOrigin
    public String addFavorite(Principal principal, @PathVariable(value = "itemId") Integer itemId) throws Exception {
        favoriteService.addFavorite(principal.getName(), itemId);
        return "Item " + itemId + " added to favorites";
    }

    @DeleteMapping(value = "/remove/{itemId}")
    @CrossOrigin
    public String removeFavorite(Principal principal, @PathVariable(value = "itemId") Integer itemId) throws Exception {
        favoriteService.removeFavorite(principal.getName(), itemId);
        return "Item " + itemId + " removed from favorites";
    }
}
