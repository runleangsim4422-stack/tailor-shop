package com.leangsim.tailorshop.service;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.common.PageResponse;
import com.leangsim.tailorshop.dto.common.SearchCriteria;

public interface AuditLogService {
    ApiResponse<Void> logAction(String username, String action, String entityName, Long entityId, String oldValue, String newValue, String ipAddress);
}