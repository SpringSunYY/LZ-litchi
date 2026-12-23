package com.lz.module.infra.service.printTemplate;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.lz.framework.common.enums.CommonWhetherEnum;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.json.JsonUtils;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.security.core.util.SecurityFrameworkUtils;
import com.lz.module.infra.controller.admin.printTemplate.vo.*;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import com.lz.module.infra.dal.mysql.printTemplate.PrintTemplateMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.lz.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.lz.module.infra.enums.ErrorCodeConstants.*;

/**
 * 打印模板 Service 实现类
 *
 * <p>fieldConfig / printConfig / sourceConfig / versionHistory 在 DO 中是 JSON 字符串，
 * 在 VO 中是对象（或对象列表），本类负责两者的双向转换；转换失败时抛出业务异常。
 *
 * @author 荔枝软件
 */
@Service
@Validated
@Slf4j
public class PrintTemplateServiceImpl implements PrintTemplateService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Resource
    private PrintTemplateMapper printTemplateMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPrintTemplate(PrintTemplateSaveReqVO createReqVO) {
        // VO 转 DO，并序列化 JSON 字段
        PrintTemplateDO printTemplate = BeanUtils.toBean(createReqVO, PrintTemplateDO.class);
        fillJsonFields(printTemplate, createReqVO);
        // 初始化版本
        if (printTemplate.getCurrentVersion() == null) {
            printTemplate.setCurrentVersion(1);
        }
        printTemplate.setVersionHistory(buildVersionHistoryMap(printTemplate.getVersionHistory(),
                buildVersionSnapshot(printTemplate, 1, "初版")));
        // 插入
        printTemplateMapper.insert(printTemplate);
        // 如果是默认，则把同模块 + 同业务类型的其他模板置为非默认
        if (isDefault(printTemplate)) {
            printTemplateMapper.updateDefaultToNo(printTemplate.getSystemModuleType(),
                    printTemplate.getBizType(), printTemplate.getId());
        }
        // 返回
        return printTemplate.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePrintTemplate(PrintTemplateSaveReqVO updateReqVO) {
        // 校验存在
        PrintTemplateDO dbTemplate = validatePrintTemplateExists(updateReqVO.getId());
        // 更新
        PrintTemplateDO updateObj = BeanUtils.toBean(updateReqVO, PrintTemplateDO.class);
        fillJsonFields(updateObj, updateReqVO);
        // 当前版本以请求为准（在旧版本上编辑保存时，当前版本更新为该版本）
        Integer version = updateReqVO.getCurrentVersion() != null
                ? updateReqVO.getCurrentVersion() : dbTemplate.getCurrentVersion();
        updateObj.setCurrentVersion(version);
        // 同步更新该版本的历史快照：保存后版本历史里的数据必须与主表一致
        Map<Integer, PrintTemplateVersionVO> history = parseVersionHistory(dbTemplate.getVersionHistory());
        PrintTemplateVersionVO oldSnapshot = history.get(version);
        PrintTemplateVersionVO snapshot = buildVersionSnapshot(updateObj, version,
                oldSnapshot == null ? "手动保存" : oldSnapshot.getRemark());
        if (oldSnapshot != null) {
            // 保留原版本的备注、操作人、时间
            snapshot.setCreator(oldSnapshot.getCreator());
            snapshot.setCreateTime(oldSnapshot.getCreateTime());
        }
        history.put(version, snapshot);
        updateObj.setVersionHistory(JsonUtils.toJsonString(new TreeMap<>(history)));
        printTemplateMapper.updateById(updateObj);
        // 如果是默认，则把同模块 + 同业务类型的其他模板置为非默认
        if (isDefault(updateObj)) {
            printTemplateMapper.updateDefaultToNo(updateObj.getSystemModuleType(),
                    updateObj.getBizType(), updateObj.getId());
        }
    }

    @Override
    public void deletePrintTemplate(Long id) {
        // 校验存在
        validatePrintTemplateExists(id);
        // 删除
        printTemplateMapper.deleteById(id);
    }

    @Override
    public void deletePrintTemplateListByIds(List<Long> ids) {
        // 删除
        printTemplateMapper.deleteByIds(ids);
    }


    private PrintTemplateDO validatePrintTemplateExists(Long id) {
        PrintTemplateDO printTemplate = printTemplateMapper.selectById(id);
        if (printTemplate == null) {
            throw exception(PRINT_TEMPLATE_NOT_EXISTS);
        }
        return printTemplate;
    }

    private boolean isDefault(PrintTemplateDO template) {
        return template.getIsDefault().equals(CommonWhetherEnum.WHETHER_1.getStatus());
    }

    // ==================== JSON 字段转换 ====================

    /**
     * 把 SaveReqVO 中的对象字段序列化为 DO 的 JSON 字符串
     */
    private void fillJsonFields(PrintTemplateDO printTemplate, PrintTemplateSaveReqVO reqVO) {
        printTemplate.setFieldConfig(reqVO.getFieldConfig() == null ? null
                : JsonUtils.toJsonString(reqVO.getFieldConfig()));
        printTemplate.setPrintConfig(reqVO.getPrintConfig() == null ? null
                : JsonUtils.toJsonString(reqVO.getPrintConfig()));
        printTemplate.setSourceConfig(reqVO.getSourceConfig() == null ? null
                : JsonUtils.toJsonString(reqVO.getSourceConfig()));
    }

    /**
     * DO 转 RespVO，并把 JSON 字符串解析为对象
     */
    private PrintTemplateRespVO buildRespVO(PrintTemplateDO template) {
        // DO 里这几个字段是 JSON 字符串，RespVO 里是对象，直接拷贝会触发类型转换异常，所以先忽略再手动解析
        PrintTemplateRespVO respVO = BeanUtil.toBean(template, PrintTemplateRespVO.class,
                CopyOptions.create()
                        .setIgnoreProperties("fieldConfig", "printConfig", "sourceConfig", "versionHistory"));
        respVO.setFieldConfig(parseFieldConfig(template.getFieldConfig()));
        respVO.setPrintConfig(parsePrintConfig(template.getPrintConfig()));
        respVO.setSourceConfig(parseSourceConfig(template.getSourceConfig()));
        respVO.setVersionHistory(parseVersionHistory(template.getVersionHistory()));
        return respVO;
    }

    private List<PrintTemplateFieldConfigVO> parseFieldConfig(String json) {
        if (StrUtil.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            List<PrintTemplateFieldConfigVO> list = JsonUtils.parseObject(json,
                    new TypeReference<List<PrintTemplateFieldConfigVO>>() {
                    });
            return list != null ? list : Collections.emptyList();
        } catch (Exception e) {
            log.warn("[parseFieldConfig][字段加载配置解析失败({})]", json, e);
            throw exception(PRINT_TEMPLATE_JSON_PARSE_FAIL, "fieldConfig");
        }
    }

    private PrintTemplatePrintConfigVO parsePrintConfig(String json) {
        if (StrUtil.isBlank(json)) {
            return null;
        }
        try {
            return JsonUtils.parseObject(json, PrintTemplatePrintConfigVO.class);
        } catch (Exception e) {
            log.warn("[parsePrintConfig][打印配置解析失败({})]", json, e);
            throw exception(PRINT_TEMPLATE_JSON_PARSE_FAIL, "printConfig");
        }
    }

    private PrintTemplateSourceConfigVO parseSourceConfig(String json) {
        if (StrUtil.isBlank(json)) {
            return null;
        }
        try {
            return JsonUtils.parseObject(json, PrintTemplateSourceConfigVO.class);
        } catch (Exception e) {
            log.warn("[parseSourceConfig][数据源配置解析失败({})]", json, e);
            throw exception(PRINT_TEMPLATE_JSON_PARSE_FAIL, "sourceConfig");
        }
    }

    private Map<Integer, PrintTemplateVersionVO> parseVersionHistory(String json) {
        if (StrUtil.isBlank(json)) {
            return new TreeMap<>();
        }
        try {
            Map<Integer, PrintTemplateVersionVO> map = JsonUtils.parseObject(json,
                    new TypeReference<Map<Integer, PrintTemplateVersionVO>>() {
                    });
            return map != null ? new TreeMap<>(map) : new TreeMap<>();
        } catch (Exception e) {
            log.warn("[parseVersionHistory][版本历史解析失败({})]", json, e);
            throw exception(PRINT_TEMPLATE_JSON_PARSE_FAIL, "versionHistory");
        }
    }

    // ==================== 版本控制 ====================

    /**
     * 基于 DO 当前内容构建一个版本快照
     */
    private PrintTemplateVersionVO buildVersionSnapshot(PrintTemplateDO template, Integer version, String remark) {
        return PrintTemplateVersionVO.builder()
                .version(version)
                .content(template.getContent())
                .printConfig(parsePrintConfig(template.getPrintConfig()))
                .fieldConfig(parseFieldConfig(template.getFieldConfig()))
                .sourceTarget(template.getSourceTarget())
                .sourceConfig(parseSourceConfig(template.getSourceConfig()))
                .remark(remark)
                .creator(getLoginNickname())
                .createTime(LocalDateTime.now().format(TIME_FORMATTER))
                .build();
    }

    /**
     * 把快照写入版本历史 map（返回新的 JSON 字符串）
     */
    private String buildVersionHistoryMap(String versionHistoryJson, PrintTemplateVersionVO snapshot) {
        Map<Integer, PrintTemplateVersionVO> map = parseVersionHistory(versionHistoryJson);
        map.put(snapshot.getVersion(), snapshot);
        return JsonUtils.toJsonString(new TreeMap<>(map));
    }

    private String getLoginNickname() {
        try {
            return SecurityFrameworkUtils.getLoginUserNickname();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer saveVersion(PrintTemplateSaveReqVO reqVO) {
        // 校验存在
        PrintTemplateDO template = validatePrintTemplateExists(reqVO.getId());
        // 用当前页面提交的数据更新主表（保存版本的同时，当前数据也要更新）
        PrintTemplateDO updateObj = BeanUtil.toBean(reqVO, PrintTemplateDO.class,
                CopyOptions.create().setIgnoreProperties("fieldConfig", "printConfig", "sourceConfig"));
        fillJsonFields(updateObj, reqVO);
        // 新版本号取「历史最大版本 + 1」：查看旧版本（如当前版本 3，但已有 1~4）时保存，
        // 不能简单用 currentVersion + 1，否则会覆盖已存在的版本 4
        int maxVersion = template.getCurrentVersion() == null ? 0 : template.getCurrentVersion();
        for (Map.Entry<Integer, PrintTemplateVersionVO> entry : parseVersionHistory(template.getVersionHistory()).entrySet()) {
            Integer version = entry.getKey();
            if (version == null && entry.getValue() != null) {
                version = entry.getValue().getVersion();
            }
            maxVersion = Math.max(maxVersion, version == null ? 0 : version);
        }
        int newVersion = maxVersion + 1;
        // 版本快照基于「当前提交的数据」生成，保证版本内容与页面一致
        updateObj.setVersionHistory(buildVersionHistoryMap(template.getVersionHistory(),
                buildVersionSnapshot(updateObj, newVersion, "手动保存")));
        updateObj.setCurrentVersion(newVersion);
        printTemplateMapper.updateById(updateObj);
        return newVersion;
    }

    @Override
    public PrintTemplateRespVO getPrintTemplate(Long id, Integer version) {
        PrintTemplateDO template = validatePrintTemplateExists(id);
        PrintTemplateRespVO respVO = buildRespVO(template);
        // 指定了版本号且不是当前版本，则用版本快照覆盖返回内容
        if (version != null && !Objects.equals(version, template.getCurrentVersion())) {
            PrintTemplateVersionVO snapshot = parseVersionHistory(template.getVersionHistory()).get(version);
            if (snapshot == null) {
                throw exception(PRINT_TEMPLATE_VERSION_NOT_EXISTS, version);
            }
            respVO.setCurrentVersion(version);
            respVO.setContent(snapshot.getContent());
            respVO.setPrintConfig(snapshot.getPrintConfig());
            respVO.setFieldConfig(snapshot.getFieldConfig());
            respVO.setSourceTarget(snapshot.getSourceTarget());
            respVO.setSourceConfig(snapshot.getSourceConfig());
        }
        return respVO;
    }

    @Override
    public List<PrintTemplateSimpleRespVO> getPrintTemplateSimpleList(String systemModuleType, String code) {
        // 只查启用的模板，只返回精简字段
        return BeanUtils.toBean(printTemplateMapper.selectSimpleList(systemModuleType, code),
                PrintTemplateSimpleRespVO.class);
    }

    @Override
    public PageResult<PrintTemplatePageRespVO> getPrintTemplatePage(PrintTemplatePageReqVO pageReqVO) {
        PageResult<PrintTemplateDO> pageResult = printTemplateMapper.selectPage(pageReqVO);
        // 直接转成只含列表字段的 PageRespVO
        return new PageResult<>(BeanUtils.toBean(pageResult.getList(), PrintTemplatePageRespVO.class),
                pageResult.getTotal());
    }

    @Override
    public List<PrintTemplateDO> getPrintTemplateList(PrintTemplatePageReqVO pageReqVO) {
        return printTemplateMapper.selectList(pageReqVO);
    }

}
