package com.soschool.backendsoschool.service;

import com.soschool.backendsoschool.model.User;
import com.soschool.backendsoschool.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        if(userRepository.existsByEmail(user.getEmail())){
            throw new RuntimeException("email sudah terdaftar");
        }

        if(userRepository.existsByPhone(user.getPhone())){
            throw new RuntimeException("nomor telepon sudah terdaftar");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

}