package com.example.invoice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class InvoiceItem {
    @NotBlank(message = "Item name is required")
    private String name;
    
    @Positive(message = "Quantity must be greater than 0")
    private int quantity;
    
    @Positive(message = "Price must be greater than 0")
    private double price;

    public InvoiceItem() {}

    public InvoiceItem(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getTotal() {
        return quantity * price;
    }
}
