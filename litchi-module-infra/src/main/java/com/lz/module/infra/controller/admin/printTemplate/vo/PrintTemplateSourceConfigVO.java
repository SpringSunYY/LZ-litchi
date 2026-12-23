package com.lz.module.infra.controller.admin.printTemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 打印模板 - 数据源配置 VO
 *
 * <p>{@code source_config} 以本对象的 JSON 保存，对应 {@code source_target} 的参数。
 *
 * @author 荔枝软件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理后台 - 打印模板数据源配置")
public class PrintTemplateSourceConfigVO {

    @Schema(description = "query 参数：键为参数名，值支持 $bizId / $userId / $tenantId 变量")
    private String params;

    @Schema(description = "路径插槽参数")
    private String pathParams;

    @Schema(description = "请求头")
    private String headers;

}
