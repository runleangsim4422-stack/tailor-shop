package com.leangsim.tailorshop.enums;

/**
 * Types of inventory transactions:
 * <ul>
 *   <li>STOCK_IN - product received/purchased</li>
 *   <li>STOCK_OUT - product sold</li>
 *   <li>ADJUSTMENT - manual correction</li>
 *   <li>DAMAGE - product damaged/lost</li>
 *   <li>RETURN - product returned by customer</li>
 *   <li>SALE - sale transaction (alias for stock out)</li>
 * </ul>
 */
public enum InventoryTransactionType {
    STOCK_IN,
    STOCK_OUT,
    ADJUSTMENT,
    DAMAGE,
    RETURN,
    SALE
}
