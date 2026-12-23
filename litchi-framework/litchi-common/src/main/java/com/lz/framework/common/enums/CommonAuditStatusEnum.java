package com.lz.framework.common.enums;

import com.lz.framework.common.core.ArrayValuable;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * 公共审批状态枚举
 *
 * <p>CRM、ERP 等模块的单据审批状态统一使用本枚举，
 * 保证跨模块传递审批状态时口径一致（例如合同与销售订单一体化的审批状态）。
 *
 * @author YY
 */
@RequiredArgsConstructor
@Getter
public enum CommonAuditStatusEnum implements ArrayValuable<Integer> {
    /**
     * 未开始 BPM专用
     */
    NOT_START(-1, "未开始"),

    /**
     * 未提交（草稿）
     */
    DRAFT(0, "未提交"),
    /**
     * 审批中
     */
    PROCESS(1, "审批中"),
    /**
     * 审核通过
     */
    APPROVE(2, "审核通过"),
    /**
     * 审核不通过
     */
    REJECT(3, "审核不通过"),
    /**
     * 已取消
     */
    CANCEL(4, "已取消");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(CommonAuditStatusEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态
     */
    private final Integer status;
    /**
     * 状态名
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
