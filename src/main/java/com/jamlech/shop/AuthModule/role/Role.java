package com.jamlech.shop.AuthModule.role;

import com.jamlech.shop.AuthModule.permission.Permission;
import com.jamlech.shop.AuthModule.user.User;
import com.jamlech.shop.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@ToString(onlyExplicitlyIncluded =true)
@Entity
@Table(name = "roles",
        indexes = @Index(name = "idx_role_name", columnList = "role_name")
)
public class Role extends BaseEntity {
    @ToString.Include
    @Column(name = "role_name", nullable = false, unique = true, length = 100)
    private String roleName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "role_permissions",
            joinColumns = @JoinColumn(name = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();


    @ManyToMany(mappedBy = "roles")
    @Builder.Default
    private Set<User> users = new HashSet<>();
}
