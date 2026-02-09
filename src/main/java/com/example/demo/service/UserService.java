package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;

@Service
public class UserService {

    private static final String KEY = "USER";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // ========== CREATE ==========
    public String saveUser(User user) {

        if (user == null) {
            return "User object is null";
        }

        if (user.getId() == null) {
            return "User ID is required";
        }

        redisTemplate.opsForHash()
                .put(KEY, String.valueOf(user.getId()), user);

        return "User saved successfully";
    }

    // ========== READ ==========
    public User getUser(Integer id) {

        if (id == null) {
            return null;
        }

        Object data = redisTemplate.opsForHash()
                .get(KEY, String.valueOf(id));

        if (data == null) {
            return null;
        }

        return (User) data;
    }

    // ========== UPDATE ==========
    public String updateUser(User user) {

        if (user == null || user.getId() == null) {
            return "User or User ID cannot be null";
        }

        Boolean exists = redisTemplate.opsForHash()
                .hasKey(KEY, String.valueOf(user.getId()));

        if (Boolean.FALSE.equals(exists)) {
            return "User not found";
        }

        redisTemplate.opsForHash()
                .put(KEY, String.valueOf(user.getId()), user);

        return "User updated successfully";
    }

    // ========== DELETE ==========
    public String deleteUser(Integer id) {

        if (id == null) {
            return "User ID cannot be null";
        }

        Long result = redisTemplate.opsForHash()
                .delete(KEY, String.valueOf(id));

        if (result == null || result == 0) {
            return "User not found";
        }

        return "User deleted successfully";
    }
}
