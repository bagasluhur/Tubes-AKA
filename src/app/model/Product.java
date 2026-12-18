package app.model;

public class Product {
    private String productId;
    private String productName;
    private String category;
    private int stockQuantity;
    private double unitPrice;

    public Product(String productId, String productName, String category, int stockQuantity, double unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.stockQuantity = stockQuantity;
        this.unitPrice = unitPrice;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
}