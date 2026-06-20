package com.relatosdepapel.users.dto;

import com.relatosdepapel.users.model.UserAccount;

public record UserProfileDto(
        String id,
        String username,
        String name,
        String avatar,
        String memberSince,
        String address
) {
    public static UserProfileDto from(UserAccount user) {
        return new UserProfileDto(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getAvatar(),
                user.getMemberSince(),
                user.getAddress()
        );
    }
}
