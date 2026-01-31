package com.example.invoice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class Invoice {
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    @NotEmpty(message = "At least one item is required")
    private List<InvoiceItem> items;

    public Invoice() {}

    public Invoice(String customerName, List<InvoiceItem> items) {
        this.customerName = customerName;
        this.items = items;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<InvoiceItem> getItems() {
        return items;
    }

    public void setItems(List<InvoiceItem> items) {
        this.items = items;
    }

    public double getGrandTotal() {
        if (items == null) return 0.0;
        return items.stream()
                .mapToDouble(InvoiceItem::getTotal)
                .sum();
    }
}
