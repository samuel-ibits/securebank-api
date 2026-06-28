package com.securebank.user;

import com.securebank.common.ApiResponse;
import com.securebank.user.dto.UpdateProfileRequest;
import com.securebank.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    ApiResponse<UserResponse> me() {
        return ApiResponse.ok("Profile retrieved successfully", userService.me());
    }

    @PatchMapping("/me")
    ApiResponse<UserResponse> update(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("Profile updated successfully", userService.updateMe(request));
    }
}
