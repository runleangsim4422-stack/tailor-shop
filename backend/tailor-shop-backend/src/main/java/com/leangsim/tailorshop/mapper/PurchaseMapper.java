package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.purchase.PurchaseDto;
import com.leangsim.tailorshop.dto.purchase.PurchaseItemDto;
import com.leangsim.tailorshop.entity.Purchase;
import com.leangsim.tailorshop.entity.PurchaseItem;
import com.leangsim.tailorshop.entity.User;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface PurchaseMapper {

    @Mapping(source = "createdBy", target = "createdBy", qualifiedByName = "userToString")
    PurchaseDto toDto(Purchase purchase);

    PurchaseItemDto toItemDto(PurchaseItem item);

    @Named("userToString")
    default String userToString(User user) {
        return user == null ? null : user.getUsername();
    }
}