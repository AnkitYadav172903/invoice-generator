package com.example.invoice.controller;

import com.example.invoice.model.Invoice;
import com.example.invoice.model.InvoiceItem;
import com.example.invoice.service.PdfService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
public class InvoiceController {

    private static final Logger logger = LoggerFactory.getLogger(InvoiceController.class);
    
    @Autowired
    private PdfService pdfService;

    @GetMapping("/")
    public String home(Model model) {
        Invoice invoice = new Invoice();
        List<InvoiceItem> items = new ArrayList<>();
        items.add(new InvoiceItem("Sample Item", 1, 100.0));
        invoice.setItems(items);
        model.addAttribute("invoice", invoice);
        return "index";
    }

    @PostMapping("/generate")
    public String generateInvoice(@Valid @ModelAttribute Invoice invoice, 
                                  BindingResult bindingResult, 
                                  Model model) {
        if (bindingResult.hasErrors()) {
            logger.warn("Invoice validation failed");
            model.addAttribute("error", "Please fill all required fields correctly");
            return "index";
        }
        
        try {
            String filePath = pdfService.createInvoice(invoice);
            logger.info("Invoice generated successfully for customer: {}", invoice.getCustomerName());
            model.addAttribute("success", true);
            model.addAttribute("message", "Invoice generated successfully!");
            model.addAttribute("customerName", invoice.getCustomerName());
            model.addAttribute("grandTotal", invoice.getGrandTotal());
            model.addAttribute("itemCount", invoice.getItems().size());
            model.addAttribute("filePath", filePath);
            return "result";
        } catch (IOException e) {
            logger.error("Failed to generate invoice", e);
            model.addAttribute("error", "Failed to generate invoice: " + e.getMessage());
            return "index";
        }
    }
}
