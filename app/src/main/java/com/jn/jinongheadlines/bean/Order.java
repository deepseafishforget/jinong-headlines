package com.jn.jinongheadlines.bean;

import java.io.Serializable;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int productId;
    private String productName;
    private double productPrice;
    private int quantity;
    private double totalPrice;
    private int status; // 0=待发货 1=已发货 2=已完成
    private String createTime;

    public Order() {}

    public Order(int productId, String productName, double productPrice,
                 int quantity, double totalPrice, int status, String createTime) {
        this.productId = productId;
        this.productName = productName;
        this.productPrice = productPrice;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createTime = createTime;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public double getProductPrice() { return productPrice; }
    public void setProductPrice(double productPrice) { this.productPrice = productPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    /**
     * 获取状态文字描述
     */
    public String getStatusText() {
        switch (status) {
            case 0: return "待发货";
            case 1: return "已发货";
            case 2: return "已完成";
            default: return "未知";
        }
    }

    /**
     * 获取状态颜色（用于UI显示）
     */
    public int getStatusColorRes() {
        switch (status) {
            case 0: return android.R.color.holo_orange_dark;  // 橙色-待发货
            case 1: return android.R.color.holo_blue_dark;    // 蓝色-已发货
            case 2: return android.R.color.darker_gray;       // 灰色-已完成
            default: return android.R.color.darker_gray;
        }
    }
}
