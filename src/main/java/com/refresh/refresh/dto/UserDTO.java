package com.refresh.refresh.dto;

import com.refresh.refresh.entity.User;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UserDTO {
    private Integer userId;
    private String email;
    private String nickname;
    private String gender;
    private String role;
    private String phoneNumber;
    private String userImage;
    private String password;
    private String id;
    private Boolean userBan;
    private LocalDateTime createdAt;

    /**
     * User 엔티티를 UserDTO로 변환하는 팩토리 메소드 (보안상 기본적으로 비밀번호 제외)
     */
    public static UserDTO fromEntity(User user) {
        if (user == null) return null;
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getUserId());
        dto.setEmail(user.getEmail());
        dto.setId(user.getId());
        dto.setNickname(user.getNickname());
        dto.setGender(user.getGender());
        dto.setRole(user.getRole());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setUserImage(user.getUserImage());
        dto.setUserBan(user.getUserBan());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    /**
     * UserDTO를 User 엔티티로 변환하는 메소드
     */
    public User toEntity() {
        User user = new User();
        user.setUserId(this.userId);
        user.setEmail(this.email);
        user.setId(this.id);
        user.setNickname(this.nickname);
        user.setGender(this.gender);
        user.setRole(this.role);
        user.setPhoneNumber(this.phoneNumber);
        user.setUserImage(this.userImage);
        user.setPassword(this.password);
        user.setUserBan(this.userBan);
        user.setCreatedAt(this.createdAt);
        return user;
    }
}