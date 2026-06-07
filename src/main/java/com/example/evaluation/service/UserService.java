package com.example.evaluation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.evaluation.dto.LoginDTO;
import com.example.evaluation.dto.RegisterDTO;
import com.example.evaluation.entity.User;
import com.example.evaluation.mapper.UserMapper;
import com.example.evaluation.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public Map<String, String> register(RegisterDTO dto) {
        // 检查用户名唯一性
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setRole(dto.getRole());
        user.setCreditScore(100);  // 初始信誉分
        userMapper.insert(user);

        String token = jwtUtil.generateToken(user.getUserId(), user.getRole());
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId().toString());
        return result;
    }

    public Map<String, String> login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUserId(), user.getRole());
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId().toString());
        result.put("role", user.getRole().toString());
        return result;
    }

    public User getById(Long userId) {
        return userMapper.selectById(userId);
    }
}
