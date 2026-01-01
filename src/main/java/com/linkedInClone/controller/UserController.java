package com.linkedInClone.controller;

import com.linkedInClone.dto.UserDTO;
import com.linkedInClone.model.User;
import com.linkedInClone.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @RequestBody UserDTO userDTO) {
        User user = userService.getUserEntity(id);
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setHeadline(userDTO.getHeadline());
        user.setSummary(userDTO.getSummary());
        user.setProfileImageUrl(userDTO.getProfileImageUrl());
        user.setLocation(userDTO.getLocation());
        user.setIndustry(userDTO.getIndustry());
        
        UserDTO updated = userService.updateUser(user);
        return ResponseEntity.ok(updated);
    }
}

