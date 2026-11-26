package Ecom.Ecommerce.model.order;

import java.time.LocalDateTime;

public class Order {
    private Integer orderId;
    private Long userId;
    private LocalDateTime orderDate;
    private String shippingAddress;
    private Double totalPrice;
    private OrderStatus status;

    public Order(Integer orderId, Long userId, LocalDateTime orderDate, String shippingAddress,
                 Double totalPrice, OrderStatus status) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderDate = orderDate;
        this.shippingAddress = shippingAddress;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public Integer getOrderId() {
        return this.orderId;
    }
    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Long getUserId() {
        return this.userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getOrderDate() {
        return this.orderDate;
    }
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getShippingAddress() {
        return this.shippingAddress;
    }
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public Double getTotalPrice() {
        return this.totalPrice;
    }
    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public OrderStatus getStatus() {
        return this.status;
    }
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
