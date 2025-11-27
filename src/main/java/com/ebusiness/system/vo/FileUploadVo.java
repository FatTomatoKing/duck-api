package com.ebusiness.system.vo;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class FileUploadVo {

    @Schema(description = "s3文件存储路径（不包含endpoint和桶前缀）")
    private String path;
    // 此前缀字段已弃用,目前为了兼容前端,先返回空串。
    @Schema(description = "cdn前缀")
    private String urlPrev;
}
