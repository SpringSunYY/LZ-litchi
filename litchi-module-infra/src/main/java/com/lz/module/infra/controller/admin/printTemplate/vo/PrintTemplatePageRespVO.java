package com.lz.module.infra.controller.admin.printTemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 打印模板分页 Response VO
 *
 * <p>只包含列表展示所需的字段。content / fieldConfig / printConfig / sourceConfig / versionHistory
 * 可能很大，分页不返回，需要时调用详情接口获取。
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 打印模板分页 Response VO")
@Data
public class PrintTemplatePageRespVO {

    @Schema(description = "模板编号", example = "8630")
    private Long id;

    @Schema(description = "模块", example = "erp")
    private String systemModuleType;

    @Schema(description = "模板名称", example = "销售订单打印")
    private String name;

    @Schema(description = "模板编码")
    private String code;

    @Schema(description = "业务类型", example = "2")
    private Integer bizType;

    @Schema(description = "状态", example = "1")
    private Integer status;
    /**
     * 数据源接口
     */
    @Schema(description = "数据源接口")
    private String sourceTarget;

    @Schema(description = "当前版本")
    private Integer currentVersion;

    @Schema(description = "是否默认")
    private Integer isDefault;

    @Schema(description = "备注", example = "你猜")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
