package com.arena.smc.sales.ncpRequisition;

public class NcpRequisitionModel {
    private String productId;
    private String productName;
    private String unit;
    private String categoryID;
    private boolean flag; // Default to false
    private String quantity; // Field to store the quantity (optional, can be null or empty if not provided)
    private String batchNumber;
    private String expireDate;

    // Constructor to initialize productId, productName, and flag
    public NcpRequisitionModel(String productId, String productName,String unit,String categoryID) {
        this.productId = productId;
        this.productName = productName;
        this.unit = unit;
        this.categoryID = categoryID;
        this.flag = false; // Default value
        this.quantity = ""; // Default to empty string if no quantity is provided
        this.batchNumber = ""; // Default to empty string if no quantity is provided
        this.expireDate = ""; // Default to empty string if no quantity is provided
    }

    // Getter and Setter for productId
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    // Getter and Setter for productName
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getUnit() {
        return unit;
    }

    public String getCategoryID() {
        return categoryID;
    }

    // Getter and Setter for flag (used to track selection)
    public boolean isFlag() {
        return flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }

    // Getter and Setter for quantity
    public String getQuantity() {
        return quantity;
    }

    public void setQuantity(String quantity) {
        this.quantity = quantity;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(String expireDate) {
        this.expireDate = expireDate;
    }
}