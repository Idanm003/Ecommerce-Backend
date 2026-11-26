package Ecom.Ecommerce.service.item;

import Ecom.Ecommerce.model.item.Item;

import java.util.List;

public interface ItemService {
    List<Item> getAllItems();
    Item getItemById(Integer itemId);
    List<Item> searchItemsByName(String name);
}
