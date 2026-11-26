package Ecom.Ecommerce.repository.order;

import Ecom.Ecommerce.model.order.Order;
import Ecom.Ecommerce.model.order.OrderStatus;

import java.util.List;

public interface OrderRepo {
    Integer createOrder(Order order) throws Exception;
    Order getOrderById(Integer orderId);
    Order getTempOrderByUserId(Long userId);
    List<Order> getOrdersByUserId(Long userId);
    void updateOrderTotalPrice(Integer orderId, Double totalPrice) throws Exception;
    void updateOrderStatus(Integer orderId, OrderStatus status) throws Exception;
    void deleteOrderById(Integer orderId) throws Exception;
}
