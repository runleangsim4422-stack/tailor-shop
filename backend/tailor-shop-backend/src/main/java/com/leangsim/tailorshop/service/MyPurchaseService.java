package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.sale.CheckoutRequestDto;
import com.leangsim.tailorshop.dto.sale.SaleDto;

import java.util.List;

public interface MyPurchaseService {
    SaleDto checkout(CheckoutRequestDto dto);
    List<SaleDto> myPurchases();

}