package com.ebusiness.rouyi.controller;

import com.ebusiness.aop.AuditOperation;
import com.ebusiness.business.merchant.service.MerchantTypeConfigService;
import com.ebusiness.business.payout.dto.rsp.DropDownMerchantRspDto;
import com.ebusiness.business.payout.service.MerchantService;
import com.ebusiness.constant.ErrorCodeConstants;
import com.ebusiness.mvc.authentication.CurrLoginUser;
import com.ebusiness.mvc.authentication.LoginUser;
import com.ebusiness.mvc.exception.ExceptionUtil;
import com.ebusiness.mvc.vo.ResponseResult;
import com.ebusiness.rouyi.domain.AjaxResult;
import com.ebusiness.rouyi.entity.SysRole;
import com.ebusiness.rouyi.entity.SysUser;
import com.ebusiness.rouyi.page.TableDataInfo;
import com.ebusiness.rouyi.service.ISysRoleService;
import com.ebusiness.rouyi.service.ISysUserService;
import com.ebusiness.rouyi.util.RuoyiStringUtils;
import com.ebusiness.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户信息
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController
{
    private static final String SWAGGER_TAG_DROP_DOWN_SYSTEM_USER = "下拉";

    @Resource
    private UserService customUserService;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Resource
    private MerchantService merchantService;
    @Resource
    private MerchantTypeConfigService merchantTypeConfigService;

    /**
     * 获取用户列表
     */
    @Tag(name = SWAGGER_TAG_DROP_DOWN_SYSTEM_USER)
    @Operation(summary = "用户权限-商户下拉")
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @GetMapping("/dropDown/merchant/list")
    public ResponseResult<List<DropDownMerchantRspDto>> dropDownMerchantList(
            @SuppressWarnings("unused") @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser) {
        List<DropDownMerchantRspDto> dtoList = merchantService.dropDownListAll(loginUser);
        merchantTypeConfigService.populateType(dtoList);
        return ResponseResult.ofSuccess(dtoList);
    }

    /**
     * 获取用户列表
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @GetMapping("/list")
    public TableDataInfo list(
            SysUser user)
    {
        startPage();
        List<SysUser> list = userService.selectUserList(user);
        if (list != null) {
            for (SysUser sysUser : list) {
                List<SysRole> sysRoles = roleService.selectRolePermissionListByUserId(sysUser.getUserId());
                sysUser.setRoles(sysRoles);
            }
        }
        return getDataTable(list);
    }

    /**
     * 根据用户编号获取详细信息
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @GetMapping(value = { "/", "/{userId}" })
    public AjaxResult getInfo(@PathVariable(value = "userId", required = false) Long userId)
    {
        AjaxResult ajax = AjaxResult.success();
        List<SysRole> roles = roleService.selectRoleAll();
        ajax.put("roles", SysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        if (RuoyiStringUtils.isNotNull(userId))
        {
            SysUser sysUser = userService.selectUserById(userId);
            ajax.put(AjaxResult.DATA_TAG, sysUser);
            ajax.put("roleIds", sysUser.getRoles().stream().map(SysRole::getRoleId).collect(Collectors.toList()));
        }
        return ajax;
    }

    /**
     * 新增用户
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).SYSTEM_USER_CREATE, " +
            "#spelReturnValue, #request, #loginUser, " +
            "#user)")
    @PostMapping()
    public AjaxResult add(
            @SuppressWarnings("unused") HttpServletRequest request,
            @SuppressWarnings("unused")  @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated @RequestBody SysUser user)
    {
        if (!userService.checkUserNameUnique(user)) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_CREATE_USERNAME_EXISTS, user.getUsername());
        }
        if (RuoyiStringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user)) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_CREATE_PHONE_NUMBER_EXISTS, user.getUsername());
        }
        if (RuoyiStringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user)) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_CREATE_EMAIL_EXISTS, user.getUsername());
        }

        userService.insertUser(user);
        return success();
    }

    /**
     * 修改用户
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).SYSTEM_USER_EDIT, " +
            "#spelReturnValue, #request, #loginUser, " +
            "#user)")
    @PutMapping()
    public AjaxResult edit(
            @SuppressWarnings("unused") HttpServletRequest request,
            @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated @RequestBody SysUser user)
    {
        if (user.getMerchantId() == null) {
            user.setMerchantId(""); // 空则需要修改
        }
        return toAjax(editUser(loginUser, user));
    }

    @Data
    public static class UserUpdatePassword {
        @NotBlank
        private String oldPassword;
        @NotBlank
        private String newPassword;
    }

    @PostMapping("/profile/updatePwd")
    public AjaxResult updatePwdSelf(
            @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @RequestBody @Validated UserUpdatePassword body) {
        customUserService.updatePwdByOldValue(loginUser.getId(), body.getOldPassword(), body.getNewPassword());
        return success();
    }

    @Operation(summary = "查询当前登录用户的信息")
    @GetMapping("/profile")
    public AjaxResult querySelf(
            @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser) {
        SysUser user = loginUser.getUser();
        return success(user);
    }

    @Operation(summary = "修改登录用户自己的相关信息")
    @PutMapping("/profile")
    public AjaxResult editSelf(
            @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @Validated @RequestBody SysUser user) {
        user.setId(loginUser.getId());
        user.setMerchantId(null);   // 不允许自己修改自己的商户ID 权限
        return toAjax(editUser(loginUser, user));
    }

    private int editUser(LoginUser loginUser, SysUser user) {
        if (user.getStatus() != null && user.isAdmin()) {
            // 不允许修改admin 的状态
            user.setStatus(null);
        }
        if (!userService.checkUserNameUnique(user)) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_EDIT_USERNAME_EXISTS, user.getUsername());
        }
        if (RuoyiStringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user)) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_EDIT_PHONE_NUMBER_EXISTS, user.getUsername());
        }
        if (RuoyiStringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user)) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_EDIT_EMAIL_EXISTS, user.getUsername());
        }

        // 这三个不能在这里修改。
        user.setPassword(null);
        user.setSalt(null);
        user.setTwoFactorAuthKey(null);

        user.setUpdateBy(loginUser.getNickname());
        return userService.updateUser(user);
    }

    /**
     * 删除用户
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @AuditOperation("@audit.auditRecord(" +
            "T(com.ebusiness.constant.enums.AuditEnums).SYSTEM_USER_DELETE, " +
            "#spelReturnValue, #request, #loginUser, " +
            "#userIds)")
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(
            @SuppressWarnings("unused") HttpServletRequest request,
            @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @PathVariable Long[] userIds)
    {
        if (ArrayUtils.contains(userIds, loginUser.getId())) {
            throw ExceptionUtil.business(ErrorCodeConstants.RUOYI_SYSTEM_USER_DELETE_FAILED);
        }
        return toAjax(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @PutMapping("/resetPwd")
    public AjaxResult resetPwd(@RequestBody SysUser user)
    {
        customUserService.updateUserPwd(user.getId(), user.getPassword());
        return success();
    }

    /**
     * 状态修改
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(
            @Parameter(hidden = true) @CurrLoginUser LoginUser loginUser,
            @RequestBody SysUser user)
    {
        if (user.isAdmin()) {
            throw ExceptionUtil.business(ErrorCodeConstants.SYSTEM_UNSUPPORTED, "admin status edit");
        }
        user.setUpdateBy(loginUser.getNickname());
        return toAjax(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
    @GetMapping("/authRole/{userId}")
    public AjaxResult authRole(@PathVariable("userId") Long userId)
    {
        AjaxResult ajax = AjaxResult.success();
        SysUser user = userService.selectUserById(userId);
        List<SysRole> roles = roleService.selectRolesByUserId(userId);
        ajax.put("user", user);
        ajax.put("roles", SysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return ajax;
    }

    /**
     * 用户授权角色
     */
    @PreAuthorize("@ss.hasAnyPermi('system:user:mange')")
    @PutMapping("/authRole")
    public AjaxResult insertAuthRole(Long userId, Long[] roleIds)
    {
        userService.insertUserAuth(userId, roleIds);
        return success();
    }
}
