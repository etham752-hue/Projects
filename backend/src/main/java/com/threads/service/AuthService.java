package com.threads.service;

import com.threads.dto.*;
import com.threads.model.User;
import com.threads.repository.UserRepository;
import com.threads.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public ApiResponse<?> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.error("该邮箱已被注册");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            return ApiResponse.error("该用户名已被占用");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setBio(request.getBio() != null ? request.getBio() : "");

        userRepository.save(user);

        String token = tokenProvider.generateToken(user.getId());
        UserResponse userResp = buildUserResponse(user, null);

        return ApiResponse.success("注册成功", new AuthData(token, userResp));
    }

    public ApiResponse<?> login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElse(null);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ApiResponse.error("邮箱或密码错误");
        }

        String token = tokenProvider.generateToken(user.getId());
        UserResponse userResp = buildUserResponse(user, null);

        return ApiResponse.success("登录成功", new AuthData(token, userResp));
    }

    private UserResponse buildUserResponse(User user, User currentUser) {
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setEmail(user.getEmail());
        resp.setAvatar(user.getAvatar());
        resp.setBio(user.getBio());
        resp.setFollowersCount(user.getFollowersCount());
        resp.setFollowingCount(user.getFollowingCount());
        resp.setFollowing(false);
        return resp;
    }

    public record AuthData(String token, UserResponse user) {}
}
