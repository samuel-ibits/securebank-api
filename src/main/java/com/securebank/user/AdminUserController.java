package com.securebank.user;

import com.securebank.common.ApiResponse;
import com.securebank.common.PageResponse;
import com.securebank.user.dto.UpdateUserStatusRequest;
import com.securebank.user.dto.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    PageResponse<UserResponse> list(Pageable pageable) {
        return PageResponse.from("Users retrieved successfully", userService.list(pageable));
    }

    @GetMapping("/{id}")
    ApiResponse<UserResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok("User retrieved successfully", userService.get(id));
    }

    @PatchMapping("/{id}/status")
    ApiResponse<UserResponse> status(@PathVariable UUID id,
                                     @Valid @RequestBody UpdateUserStatusRequest request,
                                     HttpServletRequest servletRequest) {
        return ApiResponse.ok("User status updated successfully", userService.updateStatus(id, request, servletRequest));
    }
}
