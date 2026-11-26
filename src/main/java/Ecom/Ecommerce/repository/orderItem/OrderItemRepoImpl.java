package Ecom.Ecommerce.repository.orderItem;

import Ecom.Ecommerce.config.TablesConfig;
import Ecom.Ecommerce.model.order.OrderItem;
import Ecom.Ecommerce.model.order.OrderItemResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderItemRepoImpl implements OrderItemRepo {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TablesConfig tablesConfig;

    @Override
    public OrderItem getOrderItem(Integer orderId, Integer itemId) {
        String sql = "SELECT * FROM " + tablesConfig.getOrderItems() +
                " WHERE order_id = ? AND item_id = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    new OrderItemMapper(),
                    orderId,
                    itemId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<OrderItem> getOrderItemsByOrderId(Integer orderId) {
        String sql = "SELECT * FROM " + tablesConfig.getOrderItems() + " WHERE order_id = ?";
        return jdbcTemplate.query(
                sql,
                new OrderItemMapper(),
                orderId
        );
    }

    @Override
    public List<OrderItemResponse> getOrderItemsDetailsByOrderId(Integer orderId) {
        String sql = "SELECT oi.item_id, i.title, i.photo_url, oi.price, oi.quantity, i.stock" +
                " FROM " + tablesConfig.getOrderItems() + " oi" +
                " JOIN " + tablesConfig.getItems() + " i ON i.item_id = oi.item_id" +
                " WHERE oi.order_id = ?" +
                " ORDER BY i.title";
        return jdbcTemplate.query(
                sql,
                new OrderItemDetailsMapper(),
                orderId
        );
    }

    @Override
    public void createOrderItem(OrderItem orderItem) throws Exception {
        String sql = "INSERT INTO " + tablesConfig.getOrderItems() +
                " (order_id, item_id, quantity, price)" +
                " VALUES (?, ?, ?, ?)";
        try {
            jdbcTemplate.update(
                    sql,
                    orderItem.getOrderId(),
                    orderItem.getItemId(),
                    orderItem.getQuantity(),
                    orderItem.getPrice()
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void updateOrderItemQuantity(Integer orderId, Integer itemId, Integer quantity) throws Exception {
        String sql = "UPDATE " + tablesConfig.getOrderItems() +
                " SET quantity = ?" +
                " WHERE order_id = ? AND item_id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    quantity,
                    orderId,
                    itemId
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void deleteOrderItem(Integer orderId, Integer itemId) throws Exception {
        String sql = "DELETE FROM " + tablesConfig.getOrderItems() +
                " WHERE order_id = ? AND item_id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    orderId,
                    itemId
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Integer countOrderItems(Integer orderId) {
        String sql = "SELECT COUNT(*) FROM " + tablesConfig.getOrderItems() + " WHERE order_id = ?";
        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                orderId
        );
    }

    @Override
    public Double getOrderTotalPrice(Integer orderId) {
        String sql = "SELECT COALESCE(SUM(quantity * price), 0) FROM " + tablesConfig.getOrderItems() +
                " WHERE order_id = ?";
        return jdbcTemplate.queryForObject(
                sql,
                Double.class,
                orderId
        );
    }
}
