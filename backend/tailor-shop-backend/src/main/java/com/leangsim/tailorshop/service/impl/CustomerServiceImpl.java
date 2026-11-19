package com.leangsim.tailorshop.service.impl;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.customer.CustomerDto;
import com.leangsim.tailorshop.dto.customer.CustomerCreateDto;
import com.leangsim.tailorshop.dto.customer.CustomerUpdateDto;
import com.leangsim.tailorshop.entity.Customer;
import com.leangsim.tailorshop.mapper.CustomerMapper;
import com.leangsim.tailorshop.repository.CustomerRepository;
import com.leangsim.tailorshop.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional
    public ApiResponse<CustomerDto> createCustomer(CustomerCreateDto dto) {
        if (customerRepository.existsByCustomerCode(dto.getCustomerCode())) {
            throw new RuntimeException("Customer code already exists");
        }
        Customer customer = customerMapper.toEntity(dto);
        Customer savedCustomer = customerRepository.save(customer);
        return ApiResponse.success("Customer created successfully", customerMapper.toDto(savedCustomer));
    }

    @Override
    @Transactional
    public ApiResponse<CustomerDto> updateCustomer(Long id, CustomerUpdateDto dto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        customerMapper.updateEntityFromDto(dto, customer);
        Customer savedCustomer = customerRepository.save(customer);
        return ApiResponse.success("Customer updated successfully", customerMapper.toDto(savedCustomer));
    }

    @Override
    @Transactional
    public ApiResponse<Void> deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new RuntimeException("Customer not found");
        }
        customerRepository.deleteById(id);
        return ApiResponse.success("Customer deleted successfully", null);
    }

    @Override
    public ApiResponse<CustomerDto> getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        return ApiResponse.success("Customer retrieved successfully", customerMapper.toDto(customer));
    }

    @Override
    public ApiResponse<PageResponse<CustomerDto>> getAllCustomers(SearchCriteria criteria) {
        Pageable pageable = buildPageable(criteria);
        Page<Customer> page = customerRepository.findAll(pageable);
        PageResponse<CustomerDto> response = new PageResponse<>(
                page.getContent().stream().map(customerMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Customers retrieved successfully", response);
    }

    @Override
    public ApiResponse<PageResponse<CustomerDto>> searchCustomers(String keyword, SearchCriteria criteria) {
        Pageable pageable = buildPageable(criteria);
        Page<Customer> page = customerRepository.findAll((root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }
            return cb.or(
                    cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("phone")), "%" + keyword + "%"),
                    cb.like(cb.lower(root.get("email")), "%" + keyword.toLowerCase() + "%")
            );
        }, pageable);
        PageResponse<CustomerDto> response = new PageResponse<>(
                page.getContent().stream().map(customerMapper::toDto).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
        return ApiResponse.success("Customers retrieved successfully", response);
    }

    private Pageable buildPageable(SearchCriteria criteria) {
        if (criteria == null) {
            return PageRequest.of(0, 20);
        }
        Sort sort = Sort.unsorted();
        if (criteria.getSort() != null && !criteria.getSort().isBlank()) {
            sort = Sort.by(criteria.getSort());
        }
        return PageRequest.of(criteria.getPage() != null ? criteria.getPage() : 0,
                criteria.getSize() != null ? criteria.getSize() : 20, sort);
    }
}