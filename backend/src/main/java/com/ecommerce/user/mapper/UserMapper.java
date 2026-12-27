package com.ecommerce.user.mapper;

import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.entity.User;

public final class UserMapper {

	private UserMapper() {
	}

	public static UserResponse toResponse(User user) {
		return new UserResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getRole(),
				user.isActive(), user.getCreatedAt());
	}
}
