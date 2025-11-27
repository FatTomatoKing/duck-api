package com.ebusiness.system.controller;

import com.ebusiness.config.base.properties.BaseProperties;
import com.ebusiness.mvc.vo.ResponseResult;
import com.ebusiness.system.vo.SystemInfoVo;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zard
 * @since 2025/6/23
 */

@Tag(name = "系统信息")
@RestController
@RequestMapping("/system/info")
@RequiredArgsConstructor
@Validated
@Slf4j
public class SystemInfoController {

    private final BaseProperties properties;


    @GetMapping("/version")
    public ResponseResult<SystemInfoVo> getSystemInfoVersion() {
        SystemInfoVo systemInfoVo = new SystemInfoVo();
        systemInfoVo.setAppVersion(properties.getSystem().getAppVersion());
        return ResponseResult.ofSuccess(systemInfoVo);
    }

}
