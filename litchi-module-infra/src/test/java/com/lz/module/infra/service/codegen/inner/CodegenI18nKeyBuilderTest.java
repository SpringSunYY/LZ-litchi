package com.lz.module.infra.service.codegen.inner;

import com.lz.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import com.lz.module.infra.dal.dataobject.codegen.CodegenTableDO;
import com.lz.module.infra.enums.codegen.CodegenTemplateTypeEnum;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodegenI18nKeyBuilderTest {

    private final CodegenI18nKeyBuilder builder = new CodegenI18nKeyBuilder();

    @Test
    void testBuildTableBindings() {
        CodegenTableDO table = createTable("system", "dictType");
        table.setExtendConfig(createExtendConfig("0", "infra"));
        table.setTemplateType(CodegenTemplateTypeEnum.TREE.getType());
        table.setTreeNameColumnId(1L);
        CodegenColumnDO column = createColumn(1L, "name");

        Map<String, Object> bindings = builder.buildTableBindings(table, List.of(column));

        assertEquals("infra", bindings.get("i18nModuleType"));
        assertEquals(Boolean.TRUE, bindings.get("isI18n"));
        assertEquals(Boolean.TRUE, bindings.get("isImportEnable"));
        assertEquals("infra.dictType", bindings.get("i18nPrefix"));
        assertEquals("infra.dictType.dictType", bindings.get("i18nBusinessForm"));
        assertEquals("infra.dictType.menu", bindings.get("i18nBusinessMenu"));
        assertEquals("infra.dictType.list", bindings.get("i18nBusinessList"));
        assertEquals("infra.dictType.action.create", getStringMap(bindings, "i18nAction").get("create"));
        assertEquals("infra.dictType.field.name", getStringMap(bindings, "i18nField").get("name"));
        assertEquals("infra.dictType.back.name.notEmpty", getStringMap(bindings, "i18nValidation").get("name.notEmpty"));
        assertEquals("infra.dictType.back.notExists", getStringMap(bindings, "i18nErrorBack").get("notExists"));
        assertEquals("infra.dictType.back.name.Duplicate", getStringMap(bindings, "i18nErrorBack").get("Duplicate"));
    }

    @Test
    void testBuildSubTableBindingsUsesOwnModuleType() {
        CodegenTableDO table = createTable("crm", "contact");
        table.setExtendConfig(createExtendConfig("0", "crm"));
        CodegenColumnDO column = createColumn(1L, "mobile");

        Map<String, Object> bindings = builder.buildSubTableBindings(table, List.of(column));

        assertEquals("crm.contact", bindings.get("i18nPrefix"));
        assertEquals("crm.contact.contact", bindings.get("i18nBusinessForm"));
        assertEquals("crm.contact.field.mobile", getStringMap(bindings, "i18nField").get("mobile"));
        assertEquals("crm.contact.back.mobile.notNull", getStringMap(bindings, "i18nValidation").get("mobile.notNull"));
    }

    @Test
    void testBuildBindingsWithoutI18n() {
        CodegenTableDO table = createTable("system", "dict_type");
        table.setExtendConfig(createExtendConfig("1", "infra"));

        Map<String, Object> bindings = builder.buildTableBindings(table, List.of());

        assertEquals(Boolean.FALSE, bindings.get("isI18n"));
        assertEquals(Boolean.TRUE, bindings.get("isImportEnable"));
        assertTrue(getStringMap(bindings, "i18nField").isEmpty());
    }

    private static CodegenTableDO createTable(String moduleName, String businessName) {
        CodegenTableDO table = new CodegenTableDO();
        table.setModuleName(moduleName);
        table.setBusinessName(businessName);
        table.setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        return table;
    }

    private static CodegenColumnDO createColumn(Long id, String javaField) {
        CodegenColumnDO column = new CodegenColumnDO();
        column.setId(id);
        column.setJavaField(javaField);
        return column;
    }

    private static Map<String, Object> createExtendConfig(String isI18n, String i18nModuleType) {
        Map<String, Object> extendConfig = new HashMap<>();
        extendConfig.put("isI18n", isI18n);
        extendConfig.put("i18nModuleType", i18nModuleType);
        extendConfig.put("isImport", "0");
        return extendConfig;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> getStringMap(Map<String, Object> bindings, String key) {
        return (Map<String, String>) bindings.get(key);
    }

}
