package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.inventory.InventoryTransactionDto;
import com.leangsim.tailorshop.entity.InventoryTransaction;
import com.leangsim.tailorshop.entity.User;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface InventoryTransactionMapper {

    @Mapping(source = "createdBy", target = "createdBy", qualifiedByName = "userToString")
    InventoryTransactionDto toDto(InventoryTransaction transaction);

    @Named("userToString")
    default String userToString(User user) {
        return user == null ? null : user.getUsername();
    }
}