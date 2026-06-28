package com.securebank.user;

import com.securebank.audit.AuditService;
import com.securebank.common.ApiException;
import com.securebank.security.CurrentUser;
import com.securebank.user.dto.UpdateProfileRequest;
import com.securebank.user.dto.UpdateUserStatusRequest;
import com.securebank.user.dto.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final CurrentUser currentUser;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, CurrentUser currentUser, AuditService auditService) {
        this.userRepository = userRepository;
        this.currentUser = currentUser;
        this.auditService = auditService;
    }

    public UserResponse me() {
        return UserResponse.from(currentUser.entity());
    }

    @Transactional
    public UserResponse updateMe(UpdateProfileRequest request) {
        AppUser user = currentUser.entity();
        user.updateProfile(request.firstName(), request.lastName(), request.phoneNumber());
        return UserResponse.from(user);
    }

    public Page<UserResponse> list(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    public UserResponse get(UUID id) {
        return UserResponse.from(find(id));
    }

    @Transactional
    public UserResponse updateStatus(UUID id, UpdateUserStatusRequest request, HttpServletRequest servletRequest) {
        AppUser user = find(id);
        user.changeStatus(request.status());
        auditService.record(currentUser.id(), "ADMIN_STATUS_CHANGE", servletRequest.getRemoteAddr(),
                "{\"targetUserId\":\"" + id + "\",\"status\":\"" + request.status() + "\"}");
        return UserResponse.from(user);
    }

    private AppUser find(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
    }
}
