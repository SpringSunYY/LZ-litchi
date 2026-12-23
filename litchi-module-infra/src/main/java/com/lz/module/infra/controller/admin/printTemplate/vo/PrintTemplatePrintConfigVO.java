package com.lz.module.infra.controller.admin.printTemplate.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 打印模板 - 打印配置 VO
 *
 * <p>在数据库中以上述字段拼成的 JSON 字符串保存在 {@code print_config}，
 * 请求 / 响应时以本对象传递，由 Service 负责 JSON 的双向转换。
 *
 * @author 荔枝软件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理后台 - 打印模板打印配置")
public class PrintTemplatePrintConfigVO {

    @Schema(description = "纸张", example = "A4")
    private String paper;

    @Schema(description = "朝向：portrait 纵向 / landscape 横向", example = "portrait")
    private String orientation;

    @Schema(description = "上边距（mm）", example = "10")
    private Integer marginTop;

    @Schema(description = "下边距（mm）", example = "10")
    private Integer marginBottom;

    @Schema(description = "左边距（mm）", example = "10")
    private Integer marginLeft;

    @Schema(description = "右边距（mm）", example = "10")
    private Integer marginRight;

    @Schema(description = "套打横向偏移（mm）", example = "0")
    private Integer offsetX;

    @Schema(description = "套打纵向偏移（mm）", example = "0")
    private Integer offsetY;

    @Schema(description = "自定义纸张宽度（mm），paper=CUSTOM 时生效", example = "241")
    private Integer paperWidth;

    @Schema(description = "自定义纸张高度（mm），paper=CUSTOM 时生效", example = "140")
    private Integer paperHeight;

}
