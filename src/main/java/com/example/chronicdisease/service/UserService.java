package com.example.chronicdisease.service;

import com.example.chronicdisease.dao.User;
import com.example.chronicdisease.dao.UserRepository;
import com.example.chronicdisease.dao.PatientRecord;
import com.example.chronicdisease.dao.PatientRepository;
import com.example.chronicdisease.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id).orElse(null);
        return convertToDTO(user);
    }

    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username).orElse(null);
        return convertToDTO(user);
    }

    public UserDTO login(String username, String password) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null || user.getStatus() != null && user.getStatus() == 0) {
            return null;
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return null;
        }
        user.setLastLoginTime(new Date());
        userRepository.save(user);
        return convertToDTO(user);
    }

    public UserDTO createUser(UserDTO userDTO) {
        if (userRepository.findByUsername(userDTO.getUsername()).isPresent()) {
            return null;
        }
        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword())); // 加密密码
        String role = userDTO.getRole() != null ? userDTO.getRole() : "PATIENT";
        user.setRole(role);
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        user.setStatus(1);

        User savedUser = userRepository.save(user);

        // 如果是患者角色，自动创建患者档案
        if ("PATIENT".equals(role)) {
            PatientRecord patientRecord = new PatientRecord();
            patientRecord.setUser(savedUser);
            patientRecord.setName(savedUser.getUsername()); // 默认用用户名作为姓名
            patientRecord.setCreateTime(new Date());
            patientRepository.save(patientRecord);
        }

        return convertToDTO(savedUser);
    }

    public boolean usernameExists(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    public List<UserDTO> listUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> listUsersByRole(String role) {
        return userRepository.findByRole(role).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public boolean updateStatus(Long userId, Integer status) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return false;
        }
        user.setStatus(status);
        user.setUpdateTime(new Date());
        userRepository.save(user);
        return true;
    }

    public boolean resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());
        userRepository.save(user);
        return true;
    }

    public UserDTO updateProfile(Long userId, UserDTO userDTO) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return null;
        }
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setUpdateTime(new Date());
        User saved = userRepository.save(user);
        return convertToDTO(saved);
    }

    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            return false;
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());
        userRepository.save(user);
        return true;
    }

    private UserDTO convertToDTO(User user) {
        if (user == null) return null;

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRole(user.getRole());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setStatus(user.getStatus());
        return dto;
    }
}
