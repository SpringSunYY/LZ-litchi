package com.lz.module.infra.enums.printTemplate;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 打印模板格式化，有关代码，不可修改
 */
@Getter
@AllArgsConstructor
public enum InfraPrintTemplateFiledFormatterEnum implements ArrayValuable<String> {

    /**
     * 文本（原样输出，默认）
     */
    FILED_FORMATTER_TEXT("text", "文本"),

    /**
     * 金额（formateToYuan）
     */
    FILED_FORMATTER_FORMATE_TO_YUAN("formateToYuan", "金额"),

    /**
     * 百分比（formatePercent）
     */
    FILED_FORMATTER_FORMATE_PERCENT("formatePercent", "百分比"),

    /**
     * 日期（formatDate）
     */
    FILED_FORMATTER_FORMAT_DATE("formatDate", "日期"),

    /**
     * 时间（formatDateTime）
     */
    FILED_FORMATTER_FORMAT_DATE_TIME("formatDateTime", "时间"),

    /**
     * 字典（getDictLabel，配合字典类型使用）
     */
    FILED_FORMATTER_DICT("dict", "字典"),

    /**
     * 当前用户
     */
    FILED_FORMATTER_CURRENT_USER("currentUser", "当前用户"),

    /**
     * 当前时间
     */
    FILED_FORMATTER_CURRENT_TIME("currentTime", "当前时间"),

    /**
     * 当前日期
     */
    FILED_FORMATTER_CURRENT_DATE("currentDate", "当前日期");

    public static final String[] ARRAYS =
            Arrays.stream(values()).map(InfraPrintTemplateFiledFormatterEnum::getStatus).toArray(String[]::new);

    /**
     * 状态值
     */
    private final String status;

    /**
     * 状态名
     */
    private final String name;

    @Override
    public String[] array() {
        return ARRAYS;
    }
}
