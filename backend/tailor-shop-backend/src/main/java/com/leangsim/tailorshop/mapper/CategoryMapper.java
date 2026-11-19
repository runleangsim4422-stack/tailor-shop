package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.category.CategoryDto;
import com.leangsim.tailorshop.entity.Category;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface CategoryMapper {

    CategoryDto toDto(Category category);
}