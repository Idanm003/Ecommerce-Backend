package Ecom.Ecommerce.repository.orderItem;


import Ecom.Ecommerce.model.order.OrderItem;
import Ecom.Ecommerce.model.order.OrderItemResponse;

import java.util.List;

public interface OrderItemRepo {
    OrderItem getOrderItem(Integer orderId, Integer itemId);
    List<OrderItem> getOrderItemsByOrderId(Integer orderId);
    List<OrderItemResponse> getOrderItemsDetailsByOrderId(Integer orderId);
    void createOrderItem(OrderItem orderItem) throws Exception;
    void updateOrderItemQuantity(Integer orderId, Integer itemId, Integer quantity) throws Exception;
    void deleteOrderItem(Integer orderId, Integer itemId) throws Exception;
    Integer countOrderItems(Integer orderId);
    Double getOrderTotalPrice(Integer orderId);
}
