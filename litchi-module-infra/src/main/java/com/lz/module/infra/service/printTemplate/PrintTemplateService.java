package com.lz.module.infra.service.printTemplate;

import com.lz.framework.common.pojo.PageResult;
import com.lz.module.infra.controller.admin.printTemplate.vo.*;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 打印模板 Service 接口
 *
 * @author 荔枝软件
 */
public interface PrintTemplateService {

    /**
     * 创建打印模板
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createPrintTemplate(@Valid PrintTemplateSaveReqVO createReqVO);

    /**
     * 更新打印模板
     *
     * @param updateReqVO 更新信息
     */
    void updatePrintTemplate(@Valid PrintTemplateSaveReqVO updateReqVO);

    /**
     * 删除打印模板
     *
     * @param id 编号
     */
    void deletePrintTemplate(Long id);

    /**
    * 批量删除打印模板
    *
    * @param ids 编号
    */
    void deletePrintTemplateListByIds(List<Long> ids);

    /**
     * 获得打印模板
     *
     * @param id      编号
     * @param version 版本号，为空时返回当前版本
     * @return 打印模板响应 VO
     */
    PrintTemplateRespVO getPrintTemplate(Long id, Integer version);

    /**
     * 获得打印模板精简列表（打印时选择模板用）
     *
     * <p>只查启用的模板，只返回编号、名称、编码、是否默认。
     *
     * @param systemModuleType 模块
     * @param code             模板编码
     * @return 精简列表
     */
    List<PrintTemplateSimpleRespVO> getPrintTemplateSimpleList(String systemModuleType, String code);

    /**
     * 获得打印模板分页
     *
     * @param pageReqVO 分页查询
     * @return 打印模板分页
     */
    PageResult<PrintTemplatePageRespVO> getPrintTemplatePage(PrintTemplatePageReqVO pageReqVO);

    /**
     * 获得打印模板列表（用于导出 Excel，返回 DO 以便保留 JSON 字符串字段）
     *
     * @param pageReqVO 查询条件
     * @return 打印模板列表
     */
    List<PrintTemplateDO> getPrintTemplateList(PrintTemplatePageReqVO pageReqVO);

    /**
     * 保存当前内容为一个新版本（同时把当前数据写回主表）
     *
     * @param reqVO 当前模板数据
     * @return 新版本号
     */
    Integer saveVersion(PrintTemplateSaveReqVO reqVO);

}
