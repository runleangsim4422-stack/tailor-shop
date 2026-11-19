package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.customer.CustomerDto;
import com.leangsim.tailorshop.dto.customer.CustomerCreateDto;
import com.leangsim.tailorshop.dto.customer.CustomerUpdateDto;

public interface CustomerService {
    ApiResponse<CustomerDto> createCustomer(CustomerCreateDto dto);
    ApiResponse<CustomerDto> updateCustomer(Long id, CustomerUpdateDto dto);
    ApiResponse<Void> deleteCustomer(Long id);
    ApiResponse<CustomerDto> getCustomerById(Long id);
    ApiResponse<PageResponse<CustomerDto>> getAllCustomers(SearchCriteria criteria);
    ApiResponse<PageResponse<CustomerDto>> searchCustomers(String keyword, SearchCriteria criteria);
}