package com.threads.service;

import com.threads.dto.ApiResponse;
import com.threads.dto.UserResponse;
import com.threads.model.User;
import com.threads.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public ApiResponse<List<UserResponse>> searchUsers(String query, String currentUserId) {
        if (query == null || query.trim().isEmpty()) return ApiResponse.success("success", List.of());
        List<User> users = userRepository.searchUsers(query.trim());
        List<UserResponse> responses = users.stream()
                .map(u -> buildUserResponse(u, currentUserId)).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    public ApiResponse<UserResponse> getUserProfile(String profileUserId, String currentUserId) {
        User user = userRepository.findById(profileUserId).orElse(null);
        if (user == null) return ApiResponse.error("用户不存在");
        return ApiResponse.success("success", buildUserResponse(user, currentUserId));
    }

    @Transactional
    public ApiResponse<?> followUser(String currentUserId, String targetUserId) {
        if (currentUserId.equals(targetUserId)) return ApiResponse.error("不能关注自己");

        User currentUser = userRepository.findById(currentUserId).orElse(null);
        User targetUser = userRepository.findById(targetUserId).orElse(null);
        if (currentUser == null || targetUser == null) return ApiResponse.error("用户不存在");
        if (currentUser.getFollowing().contains(targetUser)) return ApiResponse.error("已经关注了该用户");

        currentUser.getFollowing().add(targetUser);
        targetUser.getFollowers().add(currentUser);
        currentUser.setFollowingCount(currentUser.getFollowing().size());
        targetUser.setFollowersCount(targetUser.getFollowers().size());

        userRepository.save(currentUser);
        userRepository.save(targetUser);
        return ApiResponse.success("关注成功");
    }

    @Transactional
    public ApiResponse<?> unfollowUser(String currentUserId, String targetUserId) {
        if (currentUserId.equals(targetUserId)) return ApiResponse.error("不能对自己操作");

        User currentUser = userRepository.findById(currentUserId).orElse(null);
        User targetUser = userRepository.findById(targetUserId).orElse(null);
        if (currentUser == null || targetUser == null) return ApiResponse.error("用户不存在");
        if (!currentUser.getFollowing().contains(targetUser)) return ApiResponse.error("你没有关注该用户");

        currentUser.getFollowing().remove(targetUser);
        targetUser.getFollowers().remove(currentUser);
        currentUser.setFollowingCount(currentUser.getFollowing().size());
        targetUser.setFollowersCount(targetUser.getFollowers().size());

        userRepository.save(currentUser);
        userRepository.save(targetUser);
        return ApiResponse.success("已取消关注");
    }

    public ApiResponse<List<UserResponse>> getFollowings(String userId, String currentUserId) {
        List<User> followings = userRepository.findFollowingByUserId(userId);
        List<UserResponse> responses = followings.stream()
                .map(u -> buildUserResponse(u, currentUserId)).collect(Collectors.toList());
        return ApiResponse.success("success", responses);
    }

    private UserResponse buildUserResponse(User user, String currentUserId) {
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setEmail(user.getEmail());
        resp.setAvatar(user.getAvatar());
        resp.setBio(user.getBio());
        resp.setFollowersCount(user.getFollowersCount());
        resp.setFollowingCount(user.getFollowingCount());

        boolean isFollowing = false;
        if (currentUserId != null) {
            User currentUser = userRepository.findById(currentUserId).orElse(null);
            if (currentUser != null) {
                isFollowing = currentUser.getFollowing().contains(user);
            }
        }
        resp.setFollowing(isFollowing);
        return resp;
    }
}
