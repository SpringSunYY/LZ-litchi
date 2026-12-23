package com.lz.module.infra.controller.admin.printTemplate.vo;

import com.lz.framework.common.annotation.Sortable;
import com.lz.framework.common.pojo.PageParam;
import com.lz.framework.common.validation.i18n.I18nSize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.lz.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 打印模板分页 Request VO
 *
 * @author 荔枝软件
 */
@Schema(description = "管理后台 - 打印模板分页 Request VO")
@Data
public class PrintTemplatePageReqVO extends PageParam {

    /**
    * 模块
    */
    @Schema(description = "模块", example = "1")
    private String systemModuleType;

    /**
    * 模板名称
    */
    @Schema(description = "模板名称", example = "张三")
    private String name;

    /**
    * 模板编码
    */
    @Schema(description = "模板编码")
    private String code;

    /**
    * 业务类型
    */
    @Schema(description = "业务类型", example = "2")
    private Integer bizType;

    /**
    * 状态
    */
    @Schema(description = "状态", example = "1")
    private Integer status;

    /**
    * 是否默认
    */
    @Schema(description = "是否默认")
    private Integer isDefault;

    /**
    * 创建时间
    */
    @Sortable(value = "create_time")
    @I18nSize(i18nKey = "infra.printTemplate.back.createTime.size", min = 0, max = 2, message = "创建时间长度不能超过2")
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
