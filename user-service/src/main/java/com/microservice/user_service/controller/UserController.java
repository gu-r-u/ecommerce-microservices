package com.microservice.user_service.controller;

import com.microservice.user_service.entity.User;
import com.microservice.user_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public User saveUser(@RequestBody User user) {
        return userRepository.save(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @DeleteMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                             @RequestHeader("X-User-Role") String role) throws Exception {

        Optional<User> user =userRepository.findById(id);
        if(user.isEmpty()){
            throw new Exception("user not found");
        }
        userRepository.delete(user.get());
        return "User deleted successfully";
    }

}
