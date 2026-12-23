package com.lz.module.infra.dal.mysql.printTemplate;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lz.framework.common.enums.CommonStatusEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.mybatis.core.mapper.BaseMapperX;
import com.lz.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.lz.module.infra.controller.admin.printTemplate.vo.PrintTemplatePageReqVO;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 打印模板 Mapper
 *
 * @author 荔枝软件
 */
@Mapper
public interface PrintTemplateMapper extends BaseMapperX<PrintTemplateDO> {

    /**
     * 分页查询
     *
     * <p>只查询列表展示需要的列，content / field_config / print_config / source_config / version_history
     * 可能很大，这里不查询，需要时通过 selectById 获取详情。
     */
    default PageResult<PrintTemplateDO> selectPage(PrintTemplatePageReqVO reqVO) {
        LambdaQueryWrapperX<PrintTemplateDO> query = new LambdaQueryWrapperX<>();
        // 只查询列表展示需要的列，大字段不查询
        query.select(PrintTemplateDO::getId, PrintTemplateDO::getSystemModuleType,
                PrintTemplateDO::getName, PrintTemplateDO::getCode,
                PrintTemplateDO::getBizType, PrintTemplateDO::getStatus,
                PrintTemplateDO::getCurrentVersion,
                PrintTemplateDO::getSourceTarget,
                PrintTemplateDO::getIsDefault, PrintTemplateDO::getRemark,
                PrintTemplateDO::getCreateTime);
        query.eqIfPresent(PrintTemplateDO::getSystemModuleType, reqVO.getSystemModuleType())
                .likeIfPresent(PrintTemplateDO::getName, reqVO.getName())
                .likeIfPresent(PrintTemplateDO::getCode, reqVO.getCode())
                .eqIfPresent(PrintTemplateDO::getBizType, reqVO.getBizType())
                .eqIfPresent(PrintTemplateDO::getStatus, reqVO.getStatus())
                .eqIfPresent(PrintTemplateDO::getIsDefault, reqVO.getIsDefault())
                .betweenIfPresent(PrintTemplateDO::getCreateTime, reqVO.getCreateTime())
                .applyOrderDesc(reqVO, PrintTemplateDO::getId);
        return selectPage(reqVO, query);
    }

    /**
     * 列表查询（用于导出，返回完整字段，含 content / 各种 JSON 配置）
     */
    default List<PrintTemplateDO> selectList(PrintTemplatePageReqVO reqVO) {
        LambdaQueryWrapperX<PrintTemplateDO> query = new LambdaQueryWrapperX<>();
        query.eqIfPresent(PrintTemplateDO::getSystemModuleType, reqVO.getSystemModuleType())
                .likeIfPresent(PrintTemplateDO::getName, reqVO.getName())
                .likeIfPresent(PrintTemplateDO::getCode, reqVO.getCode())
                .eqIfPresent(PrintTemplateDO::getBizType, reqVO.getBizType())
                .eqIfPresent(PrintTemplateDO::getStatus, reqVO.getStatus())
                .eqIfPresent(PrintTemplateDO::getIsDefault, reqVO.getIsDefault())
                .betweenIfPresent(PrintTemplateDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(PrintTemplateDO::getId);
        return selectList(query);
    }

    default PrintTemplateDO selectByCode(String code) {
        return selectOne(PrintTemplateDO::getCode, code);
    }

    /**
     * 精简列表查询（打印时选择模板用）
     *
     * <p>只查启用的模板，只查询 id / name / code / is_default 四列，
     * content / field_config 等大字段一律不查。
     */
    default List<PrintTemplateDO> selectSimpleList(String systemModuleType, String code) {
        LambdaQueryWrapperX<PrintTemplateDO> query = new LambdaQueryWrapperX<>();
        query.select(PrintTemplateDO::getId, PrintTemplateDO::getName,
                PrintTemplateDO::getCode, PrintTemplateDO::getIsDefault);
        query.eqIfPresent(PrintTemplateDO::getSystemModuleType, systemModuleType)
                .eqIfPresent(PrintTemplateDO::getCode, code)
                // 只返回启用的模板（CommonStatusEnum.ENABLE = 0）
                .eq(PrintTemplateDO::getStatus, CommonStatusEnum.ENABLE.getStatus())
                // 默认模板排前面
                .orderByDesc(PrintTemplateDO::getIsDefault)
                .orderByDesc(PrintTemplateDO::getId);
        return selectList(query);
    }

    /**
     * 将同模块 + 同业务类型的其他模板全部置为非默认
     *
     * @param systemModuleType 模块
     * @param bizType          业务类型
     * @param excludeId        排除的模板编号（即当前保存的模板）
     */
    default void updateDefaultToNo(String systemModuleType, Integer bizType, Long excludeId) {
        update(new PrintTemplateDO(), new LambdaUpdateWrapper<PrintTemplateDO>()
                .set(PrintTemplateDO::getIsDefault, 0)
                .eq(PrintTemplateDO::getSystemModuleType, systemModuleType)
                .eq(PrintTemplateDO::getBizType, bizType)
                .eq(PrintTemplateDO::getIsDefault, 1)
                .ne(PrintTemplateDO::getId, excludeId));
    }

}
