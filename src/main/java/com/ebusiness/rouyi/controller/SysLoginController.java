package com.ebusiness.rouyi.controller;

import com.ebusiness.mvc.authentication.CurrLoginUser;
import com.ebusiness.mvc.authentication.LoginUser;
import com.ebusiness.rouyi.domain.AjaxResult;
import com.ebusiness.rouyi.entity.SysMenu;
import com.ebusiness.rouyi.entity.SysUser;
import com.ebusiness.rouyi.service.ISysMenuService;
import com.ebusiness.rouyi.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

/**
 * 登录验证
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/online")
public class SysLoginController
{
    @Autowired
    private ISysMenuService menuService;

    @Autowired
    private SysPermissionService permissionService;

    /**
     * 获取用户信息
     * 
     * @return 用户信息
     */
    @GetMapping("getInfo")
    public AjaxResult getInfo(@Parameter(hidden = true) @CurrLoginUser LoginUser loginUser)
    {
        SysUser user = loginUser.getUser();
        user.setTwoFactorAuthKey(null);
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("user", user);
        ajax.put("roles", roles);
        ajax.put("permissions", permissions);
        return ajax;
    }

    /**
     * 获取路由信息
     * 
     * @return 路由信息
     */
    @GetMapping("getRouters")
    public AjaxResult getRouters(@Parameter(hidden = true) @CurrLoginUser LoginUser loginUser)
    {
        Long userId = loginUser.getId();
        List<SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return AjaxResult.success(menuService.buildMenus(menus));
    }
}
