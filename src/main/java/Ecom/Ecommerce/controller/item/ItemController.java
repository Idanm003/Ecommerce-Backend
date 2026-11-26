package Ecom.Ecommerce.controller.item;

import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.service.item.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/public/item")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @GetMapping(value = "/all")
    @CrossOrigin
    public List<Item> getAllItems() {
        return itemService.getAllItems();
    }

    @GetMapping(value = "/search")
    @CrossOrigin
    public List<Item> searchItemsByName(@RequestParam(value = "name", required = false) String name) {
        return itemService.searchItemsByName(name);
    }

    @GetMapping(value = "/{itemId}")
    @CrossOrigin
    public Item getItemById(@PathVariable(value = "itemId") Integer itemId) {
        return itemService.getItemById(itemId);
    }
}