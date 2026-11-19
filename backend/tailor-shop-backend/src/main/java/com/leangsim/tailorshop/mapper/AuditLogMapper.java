package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.common.ApiResponse;
import com.leangsim.tailorshop.dto.report.ExpenseReportDto;
import com.leangsim.tailorshop.entity.AuditLog;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface AuditLogMapper {


}