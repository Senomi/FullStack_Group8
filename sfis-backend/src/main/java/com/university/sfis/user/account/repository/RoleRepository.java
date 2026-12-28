package com.university.sfis.user.account.repository;

import com.university.sfis.common.enums.RoleName;
import com.university.sfis.user.account.entity.Role;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
