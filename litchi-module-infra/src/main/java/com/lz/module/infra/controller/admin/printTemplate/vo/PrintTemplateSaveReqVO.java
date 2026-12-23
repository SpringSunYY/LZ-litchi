package com.lz.module.infra.controller.admin.printTemplate.vo;

import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 打印模板新增/修改 Request VO
 *
 * <p>fieldConfig / printConfig / sourceConfig 在数据库中以 JSON 字符串存储，
 * 这里以对象（或对象列表）传递，由 Service 负责序列化。
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 打印模板新增/修改 Request VO")
@Data
public class PrintTemplateSaveReqVO {

    /**
     * 模板编号
     */
    @Schema(description = "模板编号", example = "8630")
    private Long id;

    /**
     * 模块
     */
    @Schema(description = "模块", requiredMode = Schema.RequiredMode.REQUIRED, example = "erp")
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.systemModuleType.notEmpty", message = "模块不能为空")
    private String systemModuleType;

    /**
     * 模板名称
     */
    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "销售订单打印")
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.name.notEmpty", message = "模板名称不能为空")
    private String name;

    /**
     * 模板编码
     */
    @Schema(description = "模板编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.code.notEmpty", message = "模板编码不能为空")
    private String code;

    /**
     * 业务类型
     */
    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @I18nNotNull(i18nKey = "infra.printTemplate.back.bizType.notNull", message = "业务类型不能为空")
    private Integer bizType;

    /**
     * 模板内容
     */
    @Schema(description = "模板内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.content.notEmpty", message = "模板内容不能为空")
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
    @I18nNotNull(i18nKey = "infra.printTemplate.back.status.notNull", message = "状态不能为空")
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
    @Schema(description = "当前版本", example = "1")
    private Integer currentVersion;

    /**
     * 是否默认
     */
    @Schema(description = "是否默认", requiredMode = Schema.RequiredMode.REQUIRED)
    @I18nNotNull(i18nKey = "infra.printTemplate.back.isDefault.notNull", message = "是否默认不能为空")
    private Integer isDefault;

    /**
     * 备注
     */
    @Schema(description = "备注", example = "你猜")
    private String remark;

}
