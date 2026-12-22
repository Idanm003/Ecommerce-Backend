package Ecom.Ecommerce.service.item;

import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.repository.item.ItemRepo;
import org.springframework.beans.factory.annotation.Autowired;
import Ecom.Ecommerce.exceptions.NotFoundException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepo itemRepo;

    @Override
    @Cacheable(value = "items")
    public List<Item> getAllItems() {
        return itemRepo.getAllItems();
    }

    @Override
    public Item getItemById(Integer itemId) {
        Item item = itemRepo.getItemById(itemId);
        if (item == null) {
            throw new NotFoundException("Item with id " + itemId + " not found");
        }
        return item;
    }

    @Override
    public List<Item> searchItemsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return itemRepo.getAllItems();
        }
        return itemRepo.searchItemsByName(name.trim());
    }
}
