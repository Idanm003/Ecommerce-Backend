package Ecom.Ecommerce.model.order;

public class OrderItemResponse {
    private Integer itemId;
    private String title;
    private String photoUrl;
    private Double price;
    private Integer quantity;
    private Integer stock;

    public OrderItemResponse(Integer itemId, String title, String photoUrl, Double price,
                             Integer quantity, Integer stock) {
        this.itemId = itemId;
        this.title = title;
        this.photoUrl = photoUrl;
        this.price = price;
        this.quantity = quantity;
        this.stock = stock;
    }

    public Integer getItemId() {
        return this.itemId;
    }
    public String getTitle() {
        return this.title;
    }
    public String getPhotoUrl() {
        return this.photoUrl;
    }
    public Double getPrice() {
        return this.price;
    }
    public Integer getQuantity() {
        return this.quantity;
    }
    public Integer getStock() {
        return this.stock;
    }
}
