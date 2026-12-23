package com.lz.module.infra.controller.admin.printTemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 打印模板精简 Response VO
 *
 * <p>只用于打印时选择模板：只含编号、名称、编码、是否默认，
 * 不返回 content / fieldConfig / printConfig 等大字段，选中后再调详情接口获取。
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 打印模板精简 Response VO")
@Data
public class PrintTemplateSimpleRespVO {

    @Schema(description = "模板编号", example = "8630")
    private Long id;

    @Schema(description = "模板名称", example = "销售订单打印")
    private String name;

    @Schema(description = "模板编码")
    private String code;

    @Schema(description = "是否默认", example = "1")
    private Integer isDefault;

}
