package com.example.shop;

public class Product {
    private Integer id;
    private String name;
    private String sku;
    private double price;
    private Integer categoryId;
    private Integer brandId; // <-- НОВЕ ПОЛЕ

    public Product() {}


    public Product(Integer id, String name, String sku, double price, Integer categoryId, Integer brandId) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.price = price;
        this.categoryId = categoryId;
        this.brandId = brandId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }


    public Integer getBrandId() { return brandId; }
    public void setBrandId(Integer brandId) { this.brandId = brandId; }
}