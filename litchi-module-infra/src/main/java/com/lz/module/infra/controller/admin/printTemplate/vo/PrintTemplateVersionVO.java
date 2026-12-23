package com.lz.module.infra.controller.admin.printTemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 打印模板 - 版本快照 VO
 *
 * <p>{@code version_history} 是以「版本号」为 key 的 JSON map，
 * value 为当前对象的 JSON，用于查看与回退。
 *
 * @author 荔枝软件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理后台 - 打印模板版本快照")
public class PrintTemplateVersionVO {

    @Schema(description = "版本号", example = "1")
    private Integer version;

    @Schema(description = "模板内容快照")
    private String content;

    @Schema(description = "打印配置快照")
    private PrintTemplatePrintConfigVO printConfig;

    @Schema(description = "字段加载配置快照")
    private java.util.List<PrintTemplateFieldConfigVO> fieldConfig;

    @Schema(description = "数据源接口快照")
    private String sourceTarget;

    @Schema(description = "数据源配置快照")
    private PrintTemplateSourceConfigVO sourceConfig;

    @Schema(description = "版本备注", example = "调整表头")
    private String remark;

    @Schema(description = "操作人")
    private String creator;

    @Schema(description = "创建时间")
    private String createTime;

}
