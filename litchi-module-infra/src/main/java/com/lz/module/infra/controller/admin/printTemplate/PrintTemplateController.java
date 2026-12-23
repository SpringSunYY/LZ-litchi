package com.lz.module.infra.controller.admin.printTemplate;

import com.lz.framework.apilog.core.annotation.ApiAccessLog;
import com.lz.framework.common.pojo.CommonResult;
import com.lz.framework.common.pojo.PageResult;
import com.lz.framework.common.util.object.BeanUtils;
import com.lz.framework.excel.core.util.ExcelUtils;
import com.lz.module.infra.controller.admin.printTemplate.vo.*;
import com.lz.module.infra.dal.dataobject.printTemplate.PrintTemplateDO;
import com.lz.module.infra.service.printTemplate.PrintTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static com.lz.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.lz.framework.common.pojo.CommonResult.success;

/**
 * 打印模板 Controller
 *
 * @author 荔枝软件
 */
@Tag(name = "管理后台 - 打印模板")
@RestController
@RequestMapping("/infra/print-template")
@Validated
public class PrintTemplateController {

    @Resource
    private PrintTemplateService printTemplateService;

    /**
     * 创建打印模板
     */
    @PostMapping("/create")
    @Operation(summary = "创建打印模板")
    @PreAuthorize("@ss.hasPermission('infra:print-template:create')")
    public CommonResult<Long> createPrintTemplate(@Valid @RequestBody PrintTemplateSaveReqVO createReqVO) {
        return success(printTemplateService.createPrintTemplate(createReqVO));
    }

    /**
     * 更新打印模板
     */
    @PutMapping("/update")
    @Operation(summary = "更新打印模板")
    @PreAuthorize("@ss.hasPermission('infra:print-template:update')")
    public CommonResult<Boolean> updatePrintTemplate(@Valid @RequestBody PrintTemplateSaveReqVO updateReqVO) {
        printTemplateService.updatePrintTemplate(updateReqVO);
        return success(true);
    }

    /**
     * 删除打印模板
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除打印模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:print-template:delete')")
    public CommonResult<Boolean> deletePrintTemplate(@RequestParam("id") Long id) {
        printTemplateService.deletePrintTemplate(id);
        return success(true);
    }

    /**
     * 批量删除打印模板
     */
    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号", required = true)
    @Operation(summary = "批量删除打印模板")
                @PreAuthorize("@ss.hasPermission('infra:print-template:delete')")
    public CommonResult<Boolean> deletePrintTemplateList(@RequestParam("ids") List<Long> ids) {
        printTemplateService.deletePrintTemplateListByIds(ids);
        return success(true);
    }

    /**
     * 获取打印模板详情
     *
     * @param version 版本号，为空时返回当前版本
     */
    @GetMapping("/get")
    @Operation(summary = "获得打印模板")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @Parameter(name = "version", description = "版本号，为空时返回当前版本", example = "1")
    @PreAuthorize("@ss.hasPermission('infra:print-template:query')")
    public CommonResult<PrintTemplateRespVO> getPrintTemplate(@RequestParam("id") Long id,
                                                              @RequestParam(value = "version", required = false) Integer version) {
        return success(printTemplateService.getPrintTemplate(id, version));
    }

    /**
     * 获取打印模板精简列表（打印时选择模板用）
     *
     * <p>只返回编号、名称、编码、是否默认，选中后再调 /get 获取详情。
     */
    @GetMapping("/simple-list")
    @Operation(summary = "获得打印模板精简列表")
    @Parameter(name = "systemModuleType", description = "模块", example = "erp")
    @Parameter(name = "code", description = "模板编码", example = "erp_sale_order")
    @PreAuthorize("@ss.hasPermission('infra:print-template:query')")
    public CommonResult<List<PrintTemplateSimpleRespVO>> getPrintTemplateSimpleList(
            @RequestParam(value = "systemModuleType", required = false) String systemModuleType,
            @RequestParam(value = "code", required = false) String code) {
        return success(printTemplateService.getPrintTemplateSimpleList(systemModuleType, code));
    }

    /**
     * 获取打印模板分页
     */
    @GetMapping("/page")
    @Operation(summary = "获得打印模板分页")
    @PreAuthorize("@ss.hasPermission('infra:print-template:query')")
    public CommonResult<PageResult<PrintTemplatePageRespVO>> getPrintTemplatePage(@Valid PrintTemplatePageReqVO pageReqVO) {
        return success(printTemplateService.getPrintTemplatePage(pageReqVO));
    }

    /**
     * 保存当前内容为一个新版本（同时把当前数据写回主表）
     */
    @PostMapping("/save-version")
    @Operation(summary = "保存打印模板新版本")
    @PreAuthorize("@ss.hasPermission('infra:print-template:update')")
    public CommonResult<Integer> saveVersion(@Valid @RequestBody PrintTemplateSaveReqVO reqVO) {
        return success(printTemplateService.saveVersion(reqVO));
    }

    /**
     * 导出打印模板 Excel
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出打印模板 Excel")
    @PreAuthorize("@ss.hasPermission('infra:print-template:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportPrintTemplateExcel(@Valid PrintTemplatePageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        List<PrintTemplateDO> list = printTemplateService.getPrintTemplateList(pageReqVO);
        // 导出 Excel
        ExcelUtils.write(response, "打印模板.xls", "数据", PrintTemplateExcelVO.class,
                        BeanUtils.toBean(list, PrintTemplateExcelVO.class));
    }


}
