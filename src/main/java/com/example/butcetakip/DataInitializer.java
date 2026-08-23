package com.example.butcetakip;

import com.example.butcetakip.dto.UserDTO;
import com.example.butcetakip.entity.Role;
import com.example.butcetakip.repository.UserRepository;
import com.example.butcetakip.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;

    public DataInitializer(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            UserDTO.Request adminReq = new UserDTO.Request();
            adminReq.setUsername("admin");
            adminReq.setPassword("admin123");
            userService.createUser(adminReq, Role.ROLE_ADMIN);
            System.out.println("Default admin user created: admin / admin123");
        }

        if (!userRepository.existsByUsername("user")) {
            UserDTO.Request userReq = new UserDTO.Request();
            userReq.setUsername("user");
            userReq.setPassword("user123");
            userService.createUser(userReq, Role.ROLE_USER);
            System.out.println("Default regular user created: user / user123");
        }
    }
}
