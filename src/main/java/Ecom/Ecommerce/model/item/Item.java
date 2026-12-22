package Ecom.Ecommerce.model.item;

import java.io.Serializable;

public class Item implements Serializable {
    private Integer itemId;
    private String title;
    private String photoUrl;
    private Double price;
    private Integer stock;

    public Item(Integer itemId, String title, String photoUrl, Double price, Integer stock) {
        this.itemId = itemId;
        this.title = title;
        this.photoUrl = photoUrl;
        this.price = price;
        this.stock = stock;
    }

    public Integer getItemId() {
        return this.itemId;
    }
    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public String getTitle() {
        return this.title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getPhotoUrl() {
        return this.photoUrl;
    }
    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Double getPrice() {
        return this.price;
    }
    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getStock() {
        return this.stock;
    }
    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
