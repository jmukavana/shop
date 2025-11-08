package com.jamlech.shop.AuthModule.permission;

import com.jamlech.shop.AuthModule.role.Role;
import com.jamlech.shop.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "permissions", indexes = {
        @Index(name = "idx_permission_name", columnList = "name")
})
public class Permission extends BaseEntity {

    @ToString.Include
    @Column(name = "name", nullable = false, unique = true, length = 150)
    private String permissionName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToMany(mappedBy = "permissions")
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}
