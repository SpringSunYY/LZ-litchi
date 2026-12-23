package com.lz.module.infra.dal.dataobject.printTemplate;

import com.lz.framework.tenant.core.aop.TenantIgnore;
import com.lz.module.infra.enums.printTemplate.InfraPrintTemplateBizTypeEnum;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.lz.framework.mybatis.core.dataobject.BaseDO;

/**
 * 打印模板 DO
 *
 * @author 荔枝软件
 */
@TableName("infra_print_template")
@KeySequence("infra_print_template_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore // 租户忽略
public class PrintTemplateDO extends BaseDO {

    /**
     * 模板编号
     */
    @TableId
    private Long id;
    /**
     * 模块
     *
     * 枚举 {@link com.lz.framework.common.enums.SystemModuleTypeEnum 对应的类}
     */
    private String systemModuleType;
    /**
     * 模板名称
     */
    private String name;
    /**
     * 模板编码
     */
    private String code;
    /**
     * 业务类型
     *
     * 枚举 {@link InfraPrintTemplateBizTypeEnum 对应的类}
     */
    private Integer bizType;
    /**
     * 模板内容
     */
    private String content;
    /**
     * 字段加载配置
     */
    private String fieldConfig;
    /**
     * 打印配置
     */
    private String printConfig;
    /**
     * 状态
     *
     * 枚举 {@link com.lz.framework.common.enums.CommonStatusEnum 对应的类}
     */
    private Integer status;
    /**
     * 数据源接口
     */
    private String sourceTarget;
    /**
     * 数据源配置
     */
    private String sourceConfig;
    /**
     * 当前版本
     */
    private Integer currentVersion;
    /**
     * 版本历史
     */
    private String versionHistory;
    /**
     * 是否默认
     *
     * 枚举 {@link com.lz.framework.common.enums.CommonWhetherEnum 对应的类}
     */
    private Integer isDefault;
    /**
     * 备注
     */
    private String remark;


}
