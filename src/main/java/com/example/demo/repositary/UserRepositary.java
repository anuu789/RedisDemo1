package com.example.demo.repositary;

import org.hibernate.boot.models.JpaAnnotations;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.User;

public interface UserRepositary extends JpaRepository<User, Integer> {

}
