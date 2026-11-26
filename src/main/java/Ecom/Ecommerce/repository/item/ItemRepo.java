package Ecom.Ecommerce.repository.item;

import Ecom.Ecommerce.model.item.Item;

import java.util.List;

public interface ItemRepo {
    List<Item> getAllItems();
    Item getItemById(Integer itemId);
    List<Item> searchItemsByName(String name);
    Integer decreaseStock(Integer itemId, Integer quantity) throws Exception;
}
