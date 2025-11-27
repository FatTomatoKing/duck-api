package com.ebusiness.mvc.authentication;

import com.ebusiness.rouyi.entity.SysUser;
import com.ebusiness.rouyi.service.SysPermissionService;
import java.util.Set;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;

@Slf4j
public class LoginUser {
    public static final String LOGIN_USER_ATTRIBUTE_KEY = "loginUser";

    public LoginUser(@NonNull SysUser user, SysPermissionService permissionService) {
        this.user = user;
        this.permissionService = permissionService;
    }

    private final SysPermissionService permissionService;

    /**
     * 权限列表
     */
    private volatile Set<String> permissions;

    @Getter
    private final SysUser user;

    public Set<String> getPermissions() {
        if (permissions == null) {
            synchronized (this) {
                if (permissions == null) {
                    permissions = permissionService.getMenuPermission(user);
                }
            }
        }
        return permissions;
    }

    public boolean hasPerm(String permission) {
        return getPermissions().contains(permission);
    }

    public Long getId() {
        return user.getId();
    }

    public String getNickname() {
        return user.getNickname();
    }

    public String getUsername() {
        return user.getUsername();
    }
}
