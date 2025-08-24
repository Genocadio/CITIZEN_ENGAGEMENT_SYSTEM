package com.genoyves.ces.repository;

import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
   @Query("SELECT u FROM User u WHERE u.role IN :roles AND " +
          "(LOWER(u.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
          "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
   Page<User> findByRoleInAndNameContainingIgnoreCase(@Param("roles") List<Role> roles,
                                                      @Param("name") String name,
                                                      Pageable pageable);
}