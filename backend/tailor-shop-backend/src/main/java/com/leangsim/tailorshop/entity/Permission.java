package com.leangsim.tailorshop.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Fine-grained permission that can be assigned to roles.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {

    @Column(name = "permission_code", nullable = false, unique = true)
    private String code;

    @Column(name = "description")
    private String description;

    @Column(name = "module", nullable = false, length = 50)
    private String module;
}
