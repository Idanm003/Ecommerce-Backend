package Ecom.Ecommerce.repository.orderItem;

import Ecom.Ecommerce.model.order.OrderItemResponse;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderItemDetailsMapper implements RowMapper<OrderItemResponse> {
    @Override
    public OrderItemResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new OrderItemResponse(
                rs.getInt("item_id"),
                rs.getString("title"),
                rs.getString("photo_url"),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getInt("stock")
        );
    }
}
