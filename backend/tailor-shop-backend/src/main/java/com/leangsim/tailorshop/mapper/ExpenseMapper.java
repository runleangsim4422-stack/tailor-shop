package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.expense.ExpenseDto;
import com.leangsim.tailorshop.dto.expense.ExpenseCreateDto;
import com.leangsim.tailorshop.dto.expense.ExpenseUpdateDto;
import com.leangsim.tailorshop.entity.Expense;
import com.leangsim.tailorshop.entity.User;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface ExpenseMapper {

    @Mapping(source = "createdBy", target = "createdBy", qualifiedByName = "userToString")
    ExpenseDto toDto(Expense expense);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "expenseNumber", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Expense toEntity(ExpenseCreateDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "expenseNumber", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDto(ExpenseUpdateDto dto, @MappingTarget Expense expense);

    @Named("userToString")
    default String userToString(User user) {
        return user == null ? null : user.getUsername();
    }
}