package com.congeplus.auth.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.stereotype.Repository;

import com.congeplus.auth.entities.Role;
import com.congeplus.auth.entities.User;

@Repository
@EnableJpaRepositories
public interface UserRepository  extends JpaRepository<User, UUID>{

    Optional<User> findByEmail(String email);
    Optional<User> findByRole(Role role);


}
