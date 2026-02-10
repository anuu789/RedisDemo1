package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.repositary.UserRepositary;


import java.util.Optional;

@Service
public class UserService {

    private static final String KEY = "USER_CACHE";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UserRepositary userRepository;

    // 1. Save User: DB mein save hoga phir Redis mein copy jayegi
    public String saveUser(User user) {
        if (user == null || user.getId() == null) {
            return "Invalid User Data";
        }

        // Database mein save karein
        User savedUser = userRepository.save(user);

        // Redis Cache mein update karein
        redisTemplate.opsForHash().put(KEY, String.valueOf(savedUser.getId()), savedUser);

        return "User saved successfully in DB and Cache";
    }

    // 2. Get User: Pehle Cache check karega, nahi mila toh DB se layega
    public User getUser(Integer id) {
        if (id == null) return null;

        // Step A: Redis Cache mein check karein
        User cachedUser = (User) redisTemplate.opsForHash().get(KEY, String.valueOf(id));
        if (cachedUser != null) {
            System.out.println("--- Fetching from Redis Cache ---");
            return cachedUser;
        }

        // Step B: Agar Cache mein nahi hai, DB se layein
        System.out.println("--- Fetching from Database ---");
        Optional<User> dbUser = userRepository.findById(id);
        
        if (dbUser.isPresent()) {
            // DB se milne par wapas Cache mein daal dein (future calls ke liye)
            redisTemplate.opsForHash().put(KEY, String.valueOf(id), dbUser.get());
            return dbUser.get();
        }

        return null;
    }

    // 3. Update User: DB aur Cache dono update honge
    public String updateUser(User user) {
        if (user == null || user.getId() == null) {
            return "User ID is required for update";
        }

        // Pehle check karein ki user exist karta hai ya nahi
        if (!userRepository.existsById(user.getId())) {
            return "User not found in Database";
        }

        // DB Update
        userRepository.save(user);

        // Cache Update
        redisTemplate.opsForHash().put(KEY, String.valueOf(user.getId()), user);

        return "User updated in DB and Cache";
    }

    // 4. Delete User: DB aur Cache dono se delete hoga
    public String deleteUser(Integer id) {
        if (id == null) return "ID is null";

        if (!userRepository.existsById(id)) {
            return "User not found";
        }

        // DB se delete
        userRepository.deleteById(id);

        // Cache se delete
        redisTemplate.opsForHash().delete(KEY, String.valueOf(id));

        return "User deleted from DB and Cache";
    }
}