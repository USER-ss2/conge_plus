package com.congeplus.congesplus.repository;

import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import java.util.*;
import com.congeplus.congesplus.model.*;

@Repository
@EnableJpaRepositories
public interface UserRepository extends JpaRepository<User, UUID> {

 Optional<User> findByEmail(String email);
 Optional<User> findByRole(Role role);
}
