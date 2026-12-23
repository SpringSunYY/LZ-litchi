package com.lz.module.infra.controller.admin.printTemplate.vo;
import com.alibaba.excel.annotation.ExcelProperty;
import com.lz.framework.common.enums.CommonDictTypeConstants;
import com.lz.framework.common.validation.i18n.I18nNotEmpty;
import com.lz.framework.common.validation.i18n.I18nNotNull;
import com.lz.framework.excel.core.annotations.ExcelColumnSelect;
import com.lz.framework.excel.core.annotations.ExcelI18n;
import com.lz.framework.excel.core.convert.DictConvert;
import com.lz.module.infra.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 打印模板 Excel VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 打印模板Excel VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = false)
public class PrintTemplateExcelVO {

    /**
    * 模块
    */
    @ExcelProperty(value = "模块", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.SYSTEM_MODULE_TYPE, i18n = true)
    @ExcelI18n(i18nKey = "infra.printTemplate.field.systemModuleType")
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.systemModuleType.notEmpty", message = "模块不能为空")
    private String systemModuleType;

    /**
    * 模板名称
    */
    @ExcelProperty("模板名称")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.name")
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.name.notEmpty", message = "模板名称不能为空")
    private String name;

    /**
    * 模板编码
    */
    @ExcelProperty("模板编码")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.code")
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.code.notEmpty", message = "模板编码不能为空")
    private String code;

    /**
    * 业务类型
    */
    @ExcelProperty(value = "业务类型", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = DictTypeConstants.INFRA_PRINT_TEMPLATE_BIZ_TYPE, i18n = true)
    @ExcelI18n(i18nKey = "infra.printTemplate.field.bizType")
    @I18nNotNull(i18nKey = "infra.printTemplate.back.bizType.notNull", message = "业务类型不能为空")
    private Integer bizType;

    /**
    * 模板内容
    */
    @ExcelProperty("模板内容")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.content")
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.content.notEmpty", message = "模板内容不能为空")
    private String content;


    /**
     * 字段加载配置
     */
    @ExcelProperty("字段加载配置")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.fieldConfig")
    private String fieldConfig;

    /**
    * 打印配置
    */
    @ExcelProperty("打印配置")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.printConfig")
    private String printConfig;

    /**
    * 状态
    */
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = CommonDictTypeConstants.COMMON_STATUS, i18n = true)
    @ExcelI18n(i18nKey = "infra.printTemplate.field.status")
    @I18nNotNull(i18nKey = "infra.printTemplate.back.status.notNull", message = "状态不能为空")
    private Integer status;

    /**
    * 数据源接口
    */
    @ExcelProperty("数据源接口")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.sourceTarget")
    @I18nNotEmpty(i18nKey = "infra.printTemplate.back.sourceTarget.notEmpty", message = "数据源接口不能为空")
    private String sourceTarget;

    /**
    * 数据源配置
    */
    @ExcelProperty("数据源配置")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.sourceConfig")
    private String sourceConfig;

    /**
    * 当前版本
    */
    @ExcelProperty("当前版本")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.currentVersion")
    @I18nNotNull(i18nKey = "infra.printTemplate.back.currentVersion.notNull", message = "当前版本不能为空")
    private Integer currentVersion;

    /**
    * 版本历史
    */
    @ExcelProperty("版本历史")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.versionHistory")
    private String versionHistory;

    /**
    * 是否默认
    */
    @ExcelProperty(value = "是否默认", converter = DictConvert.class)
    @ExcelColumnSelect(dictType = CommonDictTypeConstants.COMMON_WHETHER, i18n = true)
    @ExcelI18n(i18nKey = "infra.printTemplate.field.isDefault")
    @I18nNotNull(i18nKey = "infra.printTemplate.back.isDefault.notNull", message = "是否默认不能为空")
    private Integer isDefault;

    /**
    * 备注
    */
    @ExcelProperty("备注")
    @ExcelI18n(i18nKey = "infra.printTemplate.field.remark")
    private String remark;

}
