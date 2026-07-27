package com.refresh.refresh.controller;

import com.refresh.refresh.dto.UserDTO;
import com.refresh.refresh.entity.User;
import com.refresh.refresh.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers().stream()
                .map(UserDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public UserDTO getUserById(@PathVariable int id) {
        User user = userService.getUserById(id);
        return UserDTO.fromEntity(user);
    }

    @PostMapping //사용자 생성
    public UserDTO createUser(@RequestBody UserDTO userDTO) {
        User user = userDTO.toEntity();
        User savedUser = userService.createUser(user);
        return UserDTO.fromEntity(savedUser);
    }

    @PutMapping("/{id}") // 사용자 정보 수정 (관리자용)
    public UserDTO updateUser(@PathVariable int id, @RequestBody UserDTO userDTO) {
        User user = userDTO.toEntity();
        user.setUserId(id);
        User updatedUser = userService.updateUser(user);
        return UserDTO.fromEntity(updatedUser);
    }

    @DeleteMapping("/{id}") // 사용자 삭제 (관리자용)
    public String deleteUser(@PathVariable int id) {
        userService.deleteUser(id);
        return "User with ID " + id + " has been deleted.";
    }
}
