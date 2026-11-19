package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;
import com.leangsim.tailorshop.dto.user.UserDto;
import com.leangsim.tailorshop.dto.user.UserCreateDto;
import com.leangsim.tailorshop.dto.user.UserUpdateDto;

public interface UserService {
    ApiResponse<UserDto> createUser(UserCreateDto dto);
    ApiResponse<UserDto> updateUser(Long id, UserUpdateDto dto);
    ApiResponse<Void> deleteUser(Long id);
    ApiResponse<UserDto> getUserById(Long id);
    ApiResponse<PageResponse<UserDto>> getAllUsers(SearchCriteria criteria);
    ApiResponse<PageResponse<UserDto>> searchUsers(String keyword, SearchCriteria criteria);
}