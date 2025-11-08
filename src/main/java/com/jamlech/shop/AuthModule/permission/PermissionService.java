package com.jamlech.shop.AuthModule.permission;

import com.jamlech.shop.AuthModule.permission.request.PermissionRequest;
import com.jamlech.shop.AuthModule.permission.response.PermissionResponse;

public interface PermissionService {
    PermissionResponse createPermission(PermissionRequest request, String userId)
}
