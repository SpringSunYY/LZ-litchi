package com.lz.module.infra.enums.printTemplate;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 打印模板字段类型
 */
@Getter
@AllArgsConstructor
public enum InfraPrintTemplateFieldTypeEnum implements ArrayValuable<String> {

    /**
     * 表单
     */
    FIELD_TYPE_FIELD("field", "表单"),

    /**
     * 表格列
     */
    FIELD_TYPE_TABLE_COLUMN("tableColumn", "表格列"),

    /**
     * 图片
     */
    FIELD_TYPE_IMAGE("image", "图片");

    public static final String[] ARRAYS =
            Arrays.stream(values()).map(InfraPrintTemplateFieldTypeEnum::getStatus).toArray(String[]::new);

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
