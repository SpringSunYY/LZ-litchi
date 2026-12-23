package com.lz.module.infra.controller.admin.printTemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 打印模板 Response VO
 *
 * <p>fieldConfig / printConfig / sourceConfig / versionHistory 在数据库中为 JSON 字符串，
 * 这里反序列化为对象（或对象列表）返回。
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 打印模板 Response VO")
@Data
public class PrintTemplateRespVO {

    /**
     * 模板编号
     */
    @Schema(description = "模板编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "8630")
    private Long id;

    /**
     * 模块
     */
    @Schema(description = "模块", requiredMode = Schema.RequiredMode.REQUIRED, example = "erp")
    private String systemModuleType;

    /**
     * 模板名称
     */
    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售订单打印")
    private String name;

    /**
     * 模板编码
     */
    @Schema(description = "模板编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer bizType;

    /**
     * 模板内容
     */
    @Schema(description = "模板内容", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    /**
     * 字段加载配置
     */
    @Schema(description = "字段加载配置")
    private List<PrintTemplateFieldConfigVO> fieldConfig;

    /**
     * 打印配置
     */
    @Schema(description = "打印配置")
    private PrintTemplatePrintConfigVO printConfig;

    /**
     * 状态
     */
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    /**
     * 数据源接口
     */
    @Schema(description = "数据源接口")
    private String sourceTarget;

    /**
     * 数据源配置
     */
    @Schema(description = "数据源配置")
    private PrintTemplateSourceConfigVO sourceConfig;

    /**
     * 当前版本
     */
    @Schema(description = "当前版本", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer currentVersion;

    /**
     * 版本历史
     */
    @Schema(description = "版本历史")
    private Map<Integer, PrintTemplateVersionVO> versionHistory;

    /**
     * 是否默认
     */
    @Schema(description = "是否默认", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer isDefault;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "你猜")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
