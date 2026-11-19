package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.measurement.MeasurementDto;
import com.leangsim.tailorshop.dto.measurement.MeasurementCreateDto;
import com.leangsim.tailorshop.entity.Measurement;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface MeasurementMapper {

    MeasurementDto toDto(Measurement measurement);

    Measurement toEntity(MeasurementCreateDto dto);
}