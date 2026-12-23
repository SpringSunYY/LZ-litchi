package com.lz.module.infra.enums.printTemplate;

import com.lz.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 打印模板业务类型
 */
@Getter
@AllArgsConstructor
public enum InfraPrintTemplateBizTypeEnum implements ArrayValuable<String> {

    /**
     * ERP采购订单
     */
    BIZ_TYPE_1("1", "ERP采购订单"),

    /**
     * ERP销售订单
     */
    BIZ_TYPE_2("2", "ERP销售订单"),

    /**
     * ERP采购入库单
     */
    BIZ_TYPE_3("3", "ERP采购入库单"),

    /**
     * ERP采购退货单
     */
    BIZ_TYPE_4("4", "ERP采购退货单"),

    /**
     * ERP销售出库单
     */
    BIZ_TYPE_5("5", "ERP销售出库单"),

    /**
     * ERP销售退货单
     */
    BIZ_TYPE_6("6", "ERP销售退货单"),

    /**
     * ERP发货通知单
     */
    BIZ_TYPE_7("7", "ERP发货通知单"),

    /**
     * ERP应付单
     */
    BIZ_TYPE_8("8", "ERP应付单"),

    /**
     * ERP应收单
     */
    BIZ_TYPE_9("9", "ERP应收单"),

    /**
     * ERP付款单
     */
    BIZ_TYPE_10("10", "ERP付款单"),

    /**
     * ERP其它入库单
     */
    BIZ_TYPE_11("11", "ERP其它入库单"),

    /**
     * ERP其它出库单
     */
    BIZ_TYPE_12("12", "ERP其它出库单"),

    /**
     * ERP库存调拨单
     */
    BIZ_TYPE_13("13", "ERP库存调拨单"),

    /**
     * ERP库存盘点单
     */
    BIZ_TYPE_14("14", "ERP库存盘点单");

    public static final String[] ARRAYS =
            Arrays.stream(values()).map(InfraPrintTemplateBizTypeEnum::getStatus).toArray(String[]::new);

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
