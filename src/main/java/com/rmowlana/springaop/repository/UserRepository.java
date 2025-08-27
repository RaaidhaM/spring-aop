package com.rmowlana.springaop.repository;
import com.rmowlana.springaop.dto.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
}
