package com.relatosdepapel.users.repository;

import com.relatosdepapel.users.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserAccount, String> {

    Optional<UserAccount> findByUsernameIgnoreCase(String username);
}
