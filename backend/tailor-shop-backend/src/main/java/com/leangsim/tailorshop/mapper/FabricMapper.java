package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.fabric.FabricDto;
import com.leangsim.tailorshop.dto.fabric.FabricCreateDto;
import com.leangsim.tailorshop.dto.fabric.FabricUpdateDto;
import com.leangsim.tailorshop.entity.Fabric;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface FabricMapper {

    FabricDto toDto(Fabric fabric);

    Fabric toEntity(FabricCreateDto dto);

    void updateEntityFromDto(FabricUpdateDto dto, @MappingTarget Fabric fabric);
}