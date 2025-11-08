package com.jamlech.shop.AuthModule.user;

import com.jamlech.shop.AuthModule.security.SecurityUtils;
import com.jamlech.shop.AuthModule.user.request.ChangePasswordRequest;
import com.jamlech.shop.AuthModule.user.request.ProfileUpdateRequest;
import com.jamlech.shop.common.BaseController;
import com.jamlech.shop.common.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Manage user profile, password, and account lifecycle")
public class UserController extends BaseController {
    private final UserService userService;
    private final SecurityUtils securityUtils;

    @PatchMapping("/me")
    @Operation(summary = "Update current user's profile", description = "Allows authenticated users to update their profile details")
    public ResponseEntity<BaseResponse<Void>> updateProfile(
            @RequestBody @Valid ProfileUpdateRequest request,
            Authentication principal
    ) {

            userService.updateProfileInfo(request, securityUtils.getUserId(principal));
            return noContent("Profile updated successfully");

    }

    @PostMapping("/me/password")
    @Operation(summary = "Change current user's password", description = "Allows authenticated users to change their password")
    public ResponseEntity<BaseResponse<Void>> changePassword(
            @RequestBody @Valid ChangePasswordRequest request,
            Authentication principal) {
        try {
            userService.changePassword(request, securityUtils.getUserId(principal));
            return noContent("Password changed successfully");
        } catch (Exception e) {
            return internalError(e.getMessage());
        }
    }

    @PostMapping("/me/deactivate")
    @Operation(summary = "Deactivate current user's account", description = "Allows authenticated users to deactivate their account")
    public ResponseEntity<BaseResponse<Void>> deactivateAccount(Authentication principal) {
        try {
            userService.deactivateAccount(securityUtils.getUserId(principal));
            return noContent("Account deactivated successfully");
        } catch (Exception e) {
            return internalError(e.getMessage());
        }
    }

    @PostMapping("/me/reactivate")
    @Operation(summary = "Reactivate current user's account", description = "Allows authenticated users to reactivate their account")
    public ResponseEntity<BaseResponse<Void>> reactivateAccount(Authentication principal) {
        try {
            userService.reactivateAccount(securityUtils.getUserId(principal));
            return noContent("Account reactivated successfully");
        } catch (Exception e) {
            return internalError(e.getMessage());
        }
    }

    @PostMapping("/me/delete")
    @Operation(summary = "Delete current user's account", description = "Allows authenticated users to permanently delete their account")
    public ResponseEntity<BaseResponse<Void>> deleteAccount(Authentication principal) {
        try {
            userService.deleteAccount(securityUtils.getUserId(principal));
            return noContent("Account deleted successfully");
        } catch (Exception e) {
            return internalError(e.getMessage());
        }
    }
}
