package com.example.ticketresale.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ticketresale.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByPhoneNumber(String phoneNumber);
}
