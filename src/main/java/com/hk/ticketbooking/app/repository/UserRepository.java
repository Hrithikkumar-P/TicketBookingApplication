package com.hk.ticketbooking.app.repository;

import com.hk.ticketbooking.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
}
