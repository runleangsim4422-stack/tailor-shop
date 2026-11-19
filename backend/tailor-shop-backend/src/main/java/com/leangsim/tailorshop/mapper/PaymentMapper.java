package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.payment.PaymentDto;
import com.leangsim.tailorshop.entity.Payment;
import com.leangsim.tailorshop.entity.User;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = "spring")
public interface PaymentMapper {

    @Mapping(source = "createdBy", target = "createdBy", qualifiedByName = "userToString")
    PaymentDto toDto(Payment payment);

    @Named("userToString")
    default String userToString(User user) {
        return user == null ? null : user.getUsername();
    }
}