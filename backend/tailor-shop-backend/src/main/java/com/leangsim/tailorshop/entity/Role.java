package com.leangsim.tailorshop.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {

    @Column(name = "role_code", nullable = false, unique = true)
    private String roleCode;

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    @Column(name = "description")
    private String description;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private List<Permission> permissions = new ArrayList<>();

    public void addPermission(Permission permission) {
        if (permission == null) {
            return;
        }
        boolean exists = this.permissions.stream().anyMatch(existing -> {
            if (existing.getId() != null && permission.getId() != null) {
                return existing.getId().equals(permission.getId());
            }
            return existing.getCode() != null
                    && existing.getCode().equals(permission.getCode());
        });
        if (!exists) {
            this.permissions.add(permission);
        }
    }

    public void removePermission(Permission permission) {
        this.permissions.remove(permission);
    }
}