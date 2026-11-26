package Ecom.Ecommerce.model.order;

import java.util.List;

public class OrderResponse {
    private Order order;
    private List<OrderItemResponse> items;

    public OrderResponse(Order order, List<OrderItemResponse> items) {
        this.order = order;
        this.items = items;
    }

    public Order getOrder() {
        return this.order;
    }

    public List<OrderItemResponse> getItems() {
        return this.items;
    }

    public Integer getItemsCount() {
        Integer count = 0;
        for (OrderItemResponse item : this.items) {
            count += item.getQuantity();
        }
        return count;
    }
}
