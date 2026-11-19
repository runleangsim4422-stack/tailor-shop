package com.leangsim.tailorshop.mapper;

import com.leangsim.tailorshop.dto.user.UserDto;
import com.leangsim.tailorshop.dto.user.UserCreateDto;
import com.leangsim.tailorshop.dto.user.UserUpdateDto;
import com.leangsim.tailorshop.entity.Role;
import com.leangsim.tailorshop.entity.User;
import org.mapstruct.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        componentModel = "spring"
)
public interface UserMapper {

    // Entity -> DTO
    @Mapping(
            source = "roles",
            target = "roles",
            qualifiedByName = "rolesToStrings"
    )
    UserDto toDto(User user);

    // Create DTO -> Entity
    // Password and roles are handled in Service
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "userCode", ignore = true)
    @Mapping(target = "username", ignore = true)
    User toEntity(UserCreateDto dto);

    // Update DTO -> Existing Entity
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "userCode", ignore = true)
    @Mapping(target = "username", ignore = true)
    void updateEntityFromDto(
            UserUpdateDto dto,
            @MappingTarget User user
    );

    // Convert List<Role> -> List<String>
    @Named("rolesToStrings")
    default List<String> rolesToStrings(List<Role> roles) {

        if (roles == null) {
            return Collections.emptyList();
        }

        return roles.stream()
                .map(Role::getRoleCode)
                .collect(Collectors.toList());
    }
}