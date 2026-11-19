package com.leangsim.tailorshop.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility for generating unique business reference numbers.
 */
public final class NumberSequenceGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private NumberSequenceGenerator() {
    }

    public static String generate(String prefix) {
        return prefix + LocalDateTime.now().format(FORMATTER);
    }

    public static String generateCustomerCode() {
        return generate("CUS-");
    }

    public static String generateProductCode() {
        return generate("PRD-");
    }

    public static String generateFabricCode() {
        return generate("FAB-");
    }

    public static String generateSupplierCode() {
        return generate("SUP-");
    }

    public static String generateOrderNumber() {
        return generate("ORD-");
    }

    public static String generateInvoiceNumber() {
        return generate("INV-");
    }

    public static String generatePurchaseNumber() {
        return generate("PUR-");
    }

    public static String generatePaymentNumber() {
        return generate("PAY-");
    }

    public static String generateExpenseNumber() {
        return generate("EXP-");
    }
}