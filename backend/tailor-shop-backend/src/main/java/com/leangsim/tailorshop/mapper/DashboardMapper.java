package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.dashboard.DashboardDto;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface DashboardMapper {


}