package Ecom.Ecommerce.service.order;

import Ecom.Ecommerce.model.order.Order;
import Ecom.Ecommerce.model.order.OrderResponse;

import java.util.List;

public interface OrderService {
    List<Order> getAllOrders(String username);
    OrderResponse getOrderDetails(String username, Integer orderId);
    OrderResponse getTempOrder(String username);
    OrderResponse addItemToOrder(String username, Integer itemId) throws Exception;
    OrderResponse removeItemFromOrder(String username, Integer itemId) throws Exception;
    OrderResponse deleteItemFromOrder(String username, Integer itemId) throws Exception;
    OrderResponse payOrder(String username) throws Exception;
}
