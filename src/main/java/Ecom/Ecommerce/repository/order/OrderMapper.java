package Ecom.Ecommerce.repository.order;

import Ecom.Ecommerce.model.order.Order;
import Ecom.Ecommerce.model.order.OrderStatus;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderMapper implements RowMapper<Order> {
    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Order(
                rs.getInt("order_id"),
                rs.getLong("user_id"),
                rs.getTimestamp("order_date").toLocalDateTime(),
                rs.getString("shipping_address"),
                rs.getDouble("total_price"),
                OrderStatus.valueOf(rs.getString("status"))
        );
    }
}
