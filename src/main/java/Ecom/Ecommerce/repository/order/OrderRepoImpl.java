package Ecom.Ecommerce.repository.order;

import Ecom.Ecommerce.config.TablesConfig;
import Ecom.Ecommerce.model.order.Order;
import Ecom.Ecommerce.model.order.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderRepoImpl implements OrderRepo {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TablesConfig tablesConfig;

    @Override
    public Integer createOrder(Order order) throws Exception {
        String sql = "INSERT INTO " + tablesConfig.getOrders() +
                " (user_id, order_date, shipping_address, total_price, status)" +
                " VALUES (?, ?, ?, ?, ?)";
        try {
            jdbcTemplate.update(
                    sql,
                    order.getUserId(),
                    order.getOrderDate(),
                    order.getShippingAddress(),
                    order.getTotalPrice(),
                    order.getStatus().name()
            );
            return jdbcTemplate.queryForObject(
                    "SELECT LAST_INSERT_ID()",
                    Integer.class
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public Order getOrderById(Integer orderId) {
        String sql = "SELECT * FROM " + tablesConfig.getOrders() + " WHERE order_id = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    new OrderMapper(),
                    orderId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public Order getTempOrderByUserId(Long userId) {
        String sql = "SELECT * FROM " + tablesConfig.getOrders() +
                " WHERE user_id = ? AND status = ?";
        try {
            return jdbcTemplate.queryForObject(
                    sql,
                    new OrderMapper(),
                    userId,
                    OrderStatus.TEMP.name()
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        String sql = "SELECT * FROM " + tablesConfig.getOrders() +
                " WHERE user_id = ?" +
                " ORDER BY CASE WHEN status = '" + OrderStatus.TEMP.name() + "' THEN 0 ELSE 1 END, order_date DESC";
        return jdbcTemplate.query(
                sql,
                new OrderMapper(),
                userId
        );
    }

    @Override
    public void updateOrderTotalPrice(Integer orderId, Double totalPrice) throws Exception {
        String sql = "UPDATE " + tablesConfig.getOrders() +
                " SET total_price = ?" +
                " WHERE order_id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    totalPrice,
                    orderId
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void updateOrderStatus(Integer orderId, OrderStatus status) throws Exception {
        String sql = "UPDATE " + tablesConfig.getOrders() +
                " SET status = ?" +
                " WHERE order_id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    status.name(),
                    orderId
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public void deleteOrderById(Integer orderId) throws Exception {
        String sql = "DELETE FROM " + tablesConfig.getOrders() + " WHERE order_id = ?";
        try {
            jdbcTemplate.update(
                    sql,
                    orderId
            );
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }
}
