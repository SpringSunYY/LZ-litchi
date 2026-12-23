package com.lz.module.infra.service.codegen.inner;

import com.lz.framework.common.util.json.JsonUtils;
import com.lz.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import com.lz.module.infra.dal.dataobject.codegen.CodegenTableDO;
import com.lz.module.infra.enums.codegen.CodegenFrontTypeEnum;
import com.lz.module.infra.enums.codegen.CodegenTemplateTypeEnum;
import com.lz.module.infra.enums.codegen.CodegenVOTypeEnum;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodegenEngineLangTest extends CodegenEngineAbstractTest {

    private static CodegenTableDO createTable(String isI18n) {
        CodegenTableDO table = new CodegenTableDO();
        table.setScene(1);
        table.setModuleName("sale");
        table.setBusinessName("saleOut");
        table.setClassName("SaleOut");
        table.setClassComment("销售出库");
        table.setTableName("sale_out");
        table.setFrontType(CodegenFrontTypeEnum.VUE3_VBEN5_ANTD_SCHEMA.getType());
        table.setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        Map<String, Object> extendConfig = new HashMap<>();
        extendConfig.put("isI18n", isI18n);
        extendConfig.put("i18nModuleType", "sale");
        table.setExtendConfig(extendConfig);
        return table;
    }

    private static CodegenColumnDO createColumn(Long id, String javaField, String columnComment) {
        CodegenColumnDO column = new CodegenColumnDO();
        column.setId(id);
        column.setJavaField(javaField);
        column.setColumnName(javaField);
        column.setColumnComment(columnComment);
        column.setJavaType("String");
        column.setPrimaryKey(id == 1L);
        column.setListOperationResult(true);
        column.setCreateOperation(true);
        column.setUpdateOperation(true);
        return column;
    }

    @Test
    void testGenerateFrontLangFilesWhenI18nEnabled() {
        CodegenTableDO table = createTable("0");
        List<CodegenColumnDO> columns = List.of(
                createColumn(1L, "no", "出库单号"),
                createColumn(2L, "outTime", "出库时间"));

        Map<String, String> result = codegenEngine.execute(table, columns, null, null);

        assertTrue(result.containsKey("langs/saleOut-zh-CN.json"));
        assertTrue(result.containsKey("langs/saleOut-en-US.json"));

        @SuppressWarnings("unchecked")
        Map<String, Object> zh = JsonUtils.parseObject(result.get("langs/saleOut-zh-CN.json"), Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> zhRoot = (Map<String, Object>) ((Map<String, Object>) zh.get("sale")).get("saleOut");
        assertEquals("销售出库", zhRoot.get("menu"));
        assertEquals("销售出库", zhRoot.get("saleOut"));
        assertEquals("销售出库列表", zhRoot.get("list"));
        assertFalse(((Map<?, ?>) zhRoot.get("field")).containsKey("back"));

        @SuppressWarnings("unchecked")
        Map<String, Object> en = JsonUtils.parseObject(result.get("langs/saleOut-en-US.json"), Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> enRoot = (Map<String, Object>) ((Map<String, Object>) en.get("sale")).get("saleOut");
        assertEquals("sale out", enRoot.get("menu"));
        assertEquals("sale out", enRoot.get("saleOut"));
        assertEquals("sale out list", enRoot.get("list"));
        @SuppressWarnings("unchecked")
        Map<String, Object> enFields = (Map<String, Object>) enRoot.get("field");
        assertEquals("no", enFields.get("no"));
        assertEquals("out time", enFields.get("outTime"));
    }

    @Test
    void testNoLangFilesWhenI18nDisabled() {
        CodegenTableDO table = createTable("1");
        List<CodegenColumnDO> columns = List.of(createColumn(1L, "no", "出库单号"));

        Map<String, String> result = codegenEngine.execute(table, columns, null, null);

        assertFalse(result.containsKey("langs/saleOut-zh-CN.json"));
        assertFalse(result.containsKey("langs/saleOut-en-US.json"));
    }

    @Test
    void testLocalDateTimeImportInGeneratedVos() {
        codegenProperties.setVoType(CodegenVOTypeEnum.VO.getType());
        CodegenTableDO table = createTable("1");
        CodegenColumnDO createTime = createColumn(2L, "createTime", "创建时间");
        createTime.setJavaType("LocalDateTime");
        List<CodegenColumnDO> columns = List.of(createColumn(1L, "no", "出库单号"), createTime);

        Map<String, String> result = codegenEngine.execute(table, columns, null, null);

        result.forEach((filePath, content) -> {
            if (!filePath.endsWith(".java") || !content.contains("LocalDateTime")) {
                return;
            }
            assertTrue(content.contains("import java.time.LocalDateTime;"),
                    filePath + " 使用了 LocalDateTime 但缺少 import");
        });
        String respVO = result.entrySet().stream()
                .filter(e -> e.getKey().endsWith("/SaleOutRespVO.java"))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
        assertNotNull(respVO, "生成结果中缺少 SaleOutRespVO.java");
        assertTrue(respVO.contains("import java.time.LocalDateTime;"));
    }

}
