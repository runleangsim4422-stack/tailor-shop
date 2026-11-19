package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.dashboard.DashboardDto;

public interface DashboardService {
    ApiResponse<DashboardDto> getDashboardData();
}