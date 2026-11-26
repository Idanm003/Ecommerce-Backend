package Ecom.Ecommerce.repository.item;

import Ecom.Ecommerce.config.TablesConfig;
import Ecom.Ecommerce.model.item.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemRepoImpl implements ItemRepo {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TablesConfig tablesConfig;

    @Override
    public List<Item> getAllItems() {
        String sql = "SELECT * FROM " + tablesConfig.getItems() + " ORDER BY item_id";
        return jdbcTemplate.query(
                sql,
                new ItemMapper()
        );
    }

    @Override
    public Item getItemById(Integer itemId) {
        String sql = "SELECT * FROM " + tablesConfig.getItems() + " WHERE item_id = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    new ItemMapper(),
                    itemId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<Item> searchItemsByName(String name) {
        String sql = "SELECT * FROM " + tablesConfig.getItems() +
                " WHERE LOWER(title) LIKE ?" +
                " ORDER BY item_id";
        return jdbcTemplate.query(
                sql,
                new ItemMapper(),
                "%" + name.toLowerCase() + "%"
        );
    }

    @Override
    public Integer decreaseStock(Integer itemId, Integer quantity) throws Exception {
        String sql = "UPDATE " + tablesConfig.getItems() +
                " SET stock = stock - ?" +
                " WHERE item_id = ? AND stock >= ?";
        try {
            return jdbcTemplate.update(
                    sql,
                    quantity,
                    itemId,
                    quantity
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
