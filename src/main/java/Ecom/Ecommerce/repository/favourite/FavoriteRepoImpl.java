package Ecom.Ecommerce.repository.favourite;

import Ecom.Ecommerce.config.TablesConfig;
import Ecom.Ecommerce.model.item.Item;
import Ecom.Ecommerce.repository.item.ItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class FavoriteRepoImpl implements FavoriteRepo {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TablesConfig tablesConfig;

    @Override
    public List<Item> getFavoriteItemsByUserId(Long userId) {
        String sql = "SELECT i.* FROM " + tablesConfig.getItems() + " i" +
                " JOIN " + tablesConfig.getFavorites() + " f ON f.item_id = i.item_id" +
                " WHERE f.user_id = ?" +
                " ORDER BY i.item_id";
        return jdbcTemplate.query(
                sql,
                new ItemMapper(),
                userId
        );
    }

    @Override
    public boolean isItemInFavorites(Long userId, Integer itemId) {
        String sql = "SELECT COUNT(*) FROM " + tablesConfig.getFavorites() +
                " WHERE user_id = ? AND item_id = ?";
        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                userId,
                itemId
        );
        return count != null && count > 0;
    }

    @Override
    public void addFavorite(Long userId, Integer itemId) throws Exception {
        String sql = "INSERT INTO " + tablesConfig.getFavorites() +
                " (user_id, item_id)" +
                " VALUES (?, ?)";
        try {
            jdbcTemplate.update(
                    sql,
                    userId,
                    itemId
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void removeFavorite(Long userId, Integer itemId) throws Exception {
        String sql = "DELETE FROM " + tablesConfig.getFavorites() +
                " WHERE user_id = ? AND item_id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    userId,
                    itemId
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
