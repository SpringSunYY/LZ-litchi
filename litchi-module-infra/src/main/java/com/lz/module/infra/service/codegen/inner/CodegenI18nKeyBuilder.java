package com.lz.module.infra.service.codegen.inner;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.lz.module.infra.dal.dataobject.codegen.CodegenColumnDO;
import com.lz.module.infra.dal.dataobject.codegen.CodegenTableDO;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 代码生成器的国际化（i18n）参数构建器。
 *
 * <p>这个类的作用不是读取数据库里的翻译文案，而是把模板中需要用到的
 * <b>国际化 key</b> 全部在 Java 侧计算好，再以绑定参数的形式交给 Velocity。
 * 这样 SQL、Java 注解、Vue 前端都直接引用同一个 key 参数，避免每个模板各自拼接
 * {@code i18nModuleType + businessName + ...} 时出现大小写、分隔符、层级顺序不一致。</p>
 *
 * <h2>1. 统一前缀规则</h2>
 * <pre>{@code
 * i18nPrefix = {i18nModuleType}.{table.businessName}
 * }</pre>
 * <ul>
 *     <li>{@code i18nModuleType}：优先取表扩展配置 {@code extendConfig.i18nModuleType}，
 *         未配置时回退到 {@code table.moduleName}；</li>
 *     <li>{@code businessName}：使用表的业务名（驼峰格式），例如 {@code demo03Student}。</li>
 * </ul>
 * 所以学生表最终的前缀通常是 {@code infra.demo03Student}。
 *
 * <h2>2. 主表与子表</h2>
 * <p>{@link #buildTableBindings(CodegenTableDO, List)} 生成主表参数，
 * 同时还把每张子表的参数封装进 {@code subI18n} 列表，供主表模板生成主子表页面。
 * {@link #buildSubTableBindings(CodegenTableDO, List)} 只生成一张表自身的参数，
 * 子表会使用自己的 {@code i18nModuleType} 和 {@code businessName}，而不是继承主表前缀。</p>
 *
 * <h2>3. 输出参数一览</h2>
 * <table border="1">
 *     <caption>放入 Velocity bindingMap 的参数</caption>
 *     <tr><th>参数名</th><th>类型</th><th>说明</th></tr>
 *     <tr><td>{@code i18nModuleType}</td><td>String</td><td>解析后的国际化模块类型</td></tr>
 *     <tr><td>{@code isI18n}</td><td>Boolean</td><td>扩展配置 {@code isI18n == '0'} 时为 true</td></tr>
 *     <tr><td>{@code isImportEnable}</td><td>Boolean</td><td>扩展配置 {@code isImport} 不等于 {@code '1'} 时为 true</td></tr>
 *     <tr><td>{@code i18nPrefix}</td><td>String</td><td>当前表的统一 key 前缀</td></tr>
 *     <tr><td>{@code i18nBusinessForm}</td><td>String</td><td>表单标题 key，前缀 + businessName</td></tr>
 *     <tr><td>{@code i18nBusinessMenu}</td><td>String</td><td>菜单 key，前缀 + menu</td></tr>
 *     <tr><td>{@code i18nBusinessList}</td><td>String</td><td>列表标题 key，前缀 + list</td></tr>
 *     <tr><td>{@code i18nAction}</td><td>Map</td><td>功能操作 key，如 query/create/update/delete/export/import</td></tr>
 *     <tr><td>{@code i18nField}</td><td>Map</td><td>字段 key，以 Java 字段名为 map key</td></tr>
 *     <tr><td>{@code i18nValidation}</td><td>Map</td><td>字段校验 key，以“字段名.规则”为 map key</td></tr>
 *     <tr><td>{@code i18nErrorBack}</td><td>Map</td><td>后端异常 key，以异常标识为 map key</td></tr>
 *     <tr><td>{@code subI18n}</td><td>List</td><td>主表绑定的所有子表 i18n 参数</td></tr>
 * </table>
 *
 * <h2>4. 前端展示用 JSON 语言文件</h2>
 * <p>当 {@code isI18n} 开启时，{@link #buildFrontLangBindings(CodegenTableDO, List)}
 * 会额外生成 {@code zh-CN.vm} 与 {@code en-US.vm} 所需的展示文案参数：
 * {@code i18nJsonModuleType}、{@code i18nJsonBusinessName}、{@code businessNameReadable}、
 * {@code fieldReadable}。该 JSON 只包含菜单、表单标题、列表标题和字段标题，
 * 不包含后端校验/异常文案，结构为
 * {@code { moduleType: { businessName: { menu, businessName, list, field: {...} } } }}。</p>
 *
 * <h2>5. 模板使用示例</h2>
 * <pre>{@code
 * -- Velocity 模板中不再拼接字符串
 * DELETE FROM infra_i18n_key WHERE message_key = '${i18nBusinessMenu}';
 *
 * // Java 注解中使用 map 取值
 * @I18nNotNull(message = "${i18nValidation.get($column.javaField + '.notNull')}")
 *
 * // Vue 中使用 map 取值
 * label: $t('${i18nField.get($javaField)}')
 * }</pre>
 *
 * <p>子表参数由 {@code CodegenEngine} 按 {@code subIndex} 转换为
 * {@code subI18nBusinessForm}、{@code subI18nField} 等单表变量后使用。</p>
 *
 * @author 荔枝源码
 */
@Component
public class CodegenI18nKeyBuilder {

    /** 表扩展配置中自定义 i18n 模块类型的 key。 */
    public static final String I18N_MODULE_TYPE = "i18nModuleType";

    /** 表扩展配置中是否开启国际化的 key：值为字符串 "0" 时代表开启。 */
    public static final String IS_I18N = "isI18n";

    /** 表扩展配置中是否开启导入功能的 key：值为字符串 "1" 时代表关闭。 */
    public static final String IS_IMPORT = "isImport";

    /** Velocity 参数名：是否开启导入功能，模板统一使用该布尔值。 */
    public static final String IS_IMPORT_ENABLE = "isImportEnable";

    /** 国际化 key 的层级分隔符。 */
    private static final String DOT = ".";

    /** 字段层级名称，生成 {@code xxx.field.{javaField}} 形式的 key。 */
    private static final String FIELD = "field";

    /** 功能操作层级名称，生成 {@code xxx.action.{action}} 形式的 key。 */
    private static final String ACTION = "action";

    /** 后端校验/异常层级名称，生成 {@code xxx.back.xxx} 形式的 key。 */
    private static final String BACK = "back";

    /**
     * 默认生成的功能操作列表。
     *
     * <p>每个操作都会生成一个 {@code xxx.action.{action}} key，
     * map 的 key 与操作名相同，例如 {@code i18nAction.get("query")}。</p>
     */
    private static final List<String> ACTIONS = Arrays.asList("query", "create", "update", "delete", "export", "import");

    /**
     * 构建主表模板所需的全部 i18n 参数。
     *
     * <p>除了当前表自身的 {@code i18n*} 参数外，还会逐个构建子表参数，
     * 并放入 {@code subI18n} 列表。模板引擎不能直接按索引取整个 map 时，
     * 由 {@code CodegenEngine.generateSubCode()} 根据子表下标把列表元素展开为
     * {@code subI18n*} 变量。</p>
     *
     * @param table   主表定义，用于读取 moduleName、businessName、扩展配置和模板类型
     * @param columns 主表字段定义，用于生成字段 key 和校验 key
     * @return 可直接放入 Velocity bindingMap 的参数集合
     */
    public Map<String, Object> buildTableBindings(CodegenTableDO table, List<CodegenColumnDO> columns) {
        Map<String, Object> bindings = buildBindings(table, columns);
        // 供主子表模板一次性拿到所有子表的 i18n 参数
        bindings.put("subI18n", buildSubTableBindings(table, columns));
        return bindings;
    }

    /**
     * 构建单张表（主表或子表）自身的 i18n 参数。
     *
     * <p>子表必须使用自己的扩展配置和 businessName 计算前缀。例如主表是
     * {@code infra.demo03Student}，子表通常是 {@code infra.demo03Course}，
     * 不能复用主表前缀，否则前后台翻译 key 会串表。</p>
     *
     * @param table   当前表定义
     * @param columns 当前表字段定义
     * @return 当前表的 i18n 参数集合
     */
    public Map<String, Object> buildSubTableBindings(CodegenTableDO table, List<CodegenColumnDO> columns) {
        return buildBindings(table, columns);
    }

    /**
     * 构建前端展示用语言 JSON 模板所需的参数。
     *
     * <p>JSON 顶层按 {@code moduleType -> businessName} 嵌套，字段文案默认从
     * 表注释和驼峰字段名生成英文可读短语；不包含 {@code back} 等等后端异常节点。</p>
     *
     * @param table   当前表定义
     * @param columns 当前表字段定义
     * @return 前端语言 JSON 模板参数
     */
    public Map<String, Object> buildFrontLangBindings(CodegenTableDO table, List<CodegenColumnDO> columns) {
        Map<String, Object> bindings = new HashMap<>();
        bindings.put("i18nJsonModuleType", resolveModuleType(table));
        bindings.put("i18nJsonBusinessName", table.getBusinessName());
        bindings.put("businessNameReadable", toReadableEn(table.getBusinessName()));

        Map<String, String> fieldReadable = new HashMap<>();
        if (CollUtil.isNotEmpty(columns)) {
            for (CodegenColumnDO column : columns) {
                if (StrUtil.isNotEmpty(column.getJavaField())) {
                    fieldReadable.put(column.getJavaField(), toReadableEn(column.getJavaField()));
                }
            }
        }
        bindings.put("fieldReadable", fieldReadable);
        return bindings;
    }

    /**
     * 构建一张表的基础 i18n 参数，是主表和子表共用的内部方法。
     *
     * <p>生成的 key 结构如下：</p>
     * <pre>{@code
     * infra.demo03Student                          // 表单标题（i18nBusinessForm）
     * infra.demo03Student.menu                     // 菜单（i18nBusinessMenu）
     * infra.demo03Student.list                     // 列表标题（i18nBusinessList）
     * infra.demo03Student.action.query             // 功能操作（i18nAction）
     * infra.demo03Student.field.name               // 字段标题（i18nField）
     * infra.demo03Student.back.name.notEmpty       // 字段校验（i18nValidation）
     * infra.demo03Student.back.notExists           // 通用后端异常（i18nErrorBack）
     * infra.demo03Student.back.import.dataEmpty    // 导入数据为空（i18nErrorBack）
     * }</pre>
     *
     * <p>字段校验 key 的 map key 使用 {@code javaField + "." + rule}，
     * 例如 {@code name.notEmpty}；字段标题 map 直接使用 {@code javaField}，
     * 例如 {@code name}。这样模板可以按字段动态取值，又不用自己拼接前缀。</p>
     *
     * @param table   当前表定义
     * @param columns 当前表字段定义；允许为 null，此时字段和校验 map 为空
     * @return i18n 参数集合
     */
    private Map<String, Object> buildBindings(CodegenTableDO table, List<CodegenColumnDO> columns) {
        // 1. 统一前缀：i18nModuleType.businessName
        String moduleType = resolveModuleType(table);
        String prefix = moduleType + DOT + table.getBusinessName();

        // 2. 基础参数：模板通过变量名引用，不再自行拼接 key
        Map<String, Object> bindings = new HashMap<>();
        bindings.put(I18N_MODULE_TYPE, moduleType);
        // isI18n 使用字符串比较，兼容旧配置中 "0" 表示开启、其它值表示关闭的约定
        bindings.put(IS_I18N, ObjectUtil.equal(getExtendValue(table, IS_I18N), "0"));
        // isImport 使用字符串比较，兼容旧配置中 "1" 表示关闭、其它值表示开启的约定
        bindings.put(IS_IMPORT_ENABLE, ObjectUtil.notEqual(getExtendValue(table, IS_IMPORT), "1"));
        bindings.put("i18nPrefix", prefix);
        bindings.put("i18nBusinessForm", key(prefix, table.getBusinessName()));
        bindings.put("i18nBusinessMenu", key(prefix, "menu"));
        bindings.put("i18nBusinessList", key(prefix, "list"));
        bindings.put("i18nAction", buildActionKeys(prefix));
        bindings.put("i18nErrorBack", buildErrorBackKeys(prefix, columns, table));

        // 3. 字段相关参数：以 Java 字段名为索引， Velocity 中用 map.get(...) 动态取值
        Map<String, String> fieldKeys = new HashMap<>();
        Map<String, String> validationKeys = new HashMap<>();
        if (CollUtil.isNotEmpty(columns)) {
            for (CodegenColumnDO column : columns) {
                String javaField = column.getJavaField();
                if (StrUtil.isEmpty(javaField)) {
                    // 脏数据兜底：字段名为空时跳过，避免生成 ".field." 这种非法 key
                    continue;
                }
                // 字段标题：xxx.field.{javaField}
                fieldKeys.put(javaField, key(prefix, FIELD, javaField));
                // 字段校验：xxx.back.{javaField}.{rule}
                validationKeys.put(javaField + DOT + "notEmpty", key(prefix, BACK, javaField, "notEmpty"));
                validationKeys.put(javaField + DOT + "notNull", key(prefix, BACK, javaField, "notNull"));
                validationKeys.put(javaField + DOT + "size", key(prefix, BACK, javaField, "size"));
                validationKeys.put(javaField + DOT + "Duplicate", key(prefix, BACK, javaField, "Duplicate"));
            }
        }
        bindings.put("i18nField", fieldKeys);
        bindings.put("i18nValidation", validationKeys);
        return bindings;
    }

    /**
     * 构建功能操作的 key map。
     *
     * @param prefix 当前表的 i18n 前缀
     * @return key 为操作名、value 为完整 i18n key 的有序 map
     */
    private Map<String, String> buildActionKeys(String prefix) {
        // 保持固定顺序，保证生成 SQL 时的 order_num 稳定
        Map<String, String> keys = MapUtil.newHashMap(ACTIONS.size(), true);
        ACTIONS.forEach(action -> keys.put(action, key(prefix, ACTION, action)));
        return keys;
    }

    /**
     * 构建后端异常/校验错误码使用的 key map。
     *
     * <p>通用异常包括：</p>
     * <ul>
     *     <li>{@code notExists}：数据不存在</li>
     *     <li>{@code exists}：数据已存在（主子表一对一场景）</li>
     *     <li>{@code importDataEmpty}：导入数据为空</li>
     * </ul>
     * <p>树表额外包含 {@code existChildren}、{@code parentNotExists}、
     * {@code parentError}、{@code parentIsChild} 和 {@code Duplicate}。
     * 其中树表的 {@code Duplicate} 使用树名称字段生成，保证与 errorcode 模板一致。</p>
     *
     * @param prefix  当前表的 i18n 前缀
     * @param columns 当前表字段定义，用于定位树名称字段
     * @param table   当前表定义，用于判断是否树表及读取树名称列 ID
     * @return key 为异常标识、value 为完整 i18n key 的 map
     */
    private Map<String, String> buildErrorBackKeys(String prefix, List<CodegenColumnDO> columns,
                                                   CodegenTableDO table) {
        Map<String, String> keys = MapUtil.newHashMap(8, true);
        keys.put("notExists", key(prefix, BACK, "notExists"));
        keys.put("exists", key(prefix, BACK, "exists"));
        // 导入数据为空是独立的三级 key：xxx.back.import.dataEmpty
        keys.put("importDataEmpty", key(prefix, BACK, "import", "dataEmpty"));
        if (isTree(table)) {
            keys.put("existChildren", key(prefix, BACK, "existChildren"));
            keys.put("parentNotExists", key(prefix, BACK, "parentNotExists"));
            keys.put("parentError", key(prefix, BACK, "parentError"));
            keys.put("parentIsChild", key(prefix, BACK, "parentIsChild"));
            String treeNameField = findTreeNameField(table, columns);
            if (StrUtil.isNotEmpty(treeNameField)) {
                // 树表“名称重复”错误使用树名称字段，而不是固定字符串
                keys.put("Duplicate", key(prefix, BACK, treeNameField, "Duplicate"));
            }
        }
        return keys;
    }

    /**
     * 解析当前表使用的 i18n 模块类型。
     *
     * <p>优先使用 {@code extendConfig.i18nModuleType}；没有配置时回退到
     * {@code table.moduleName}，兼容未启用自定义 i18n 模块类型的老表。</p>
     *
     * @param table 当前表定义
     * @return 非空模块类型
     */
    private static String resolveModuleType(CodegenTableDO table) {
        String moduleType = getExtendValue(table, I18N_MODULE_TYPE);
        return StrUtil.isEmpty(moduleType) ? table.getModuleName() : moduleType;
    }

    /**
     * 安全读取表的扩展配置。
     *
     * @param table 当前表定义
     * @param key   扩展配置 key
     * @return 配置值；extendConfig 为 null 时返回 null
     */
    private static String getExtendValue(CodegenTableDO table, String key) {
        Map<String, Object> extendConfig = table.getExtendConfig();
        return extendConfig == null ? null : MapUtil.getStr(extendConfig, key);
    }

    /**
     * 判断当前表是否为树表。
     *
     * @param table 当前表定义
     * @return templateType 为 2、3、4 时返回 true
     */
    private static boolean isTree(CodegenTableDO table) {
        Integer templateType = table.getTemplateType();
        return templateType != null && (templateType == 2 || templateType == 3 || templateType == 4);
    }

    /**
     * 根据树名称列 ID 找到对应的 Java 字段名。
     *
     * <p>树表 Duplicate 错误码依赖这个字段名，例如树名称字段是 {@code name}，
     * 则 key 为 {@code xxx.back.name.Duplicate}。</p>
     *
     * @param table   当前表定义，提供 treeNameColumnId
     * @param columns 当前表字段定义
     * @return Java 字段名；未配置或找不到时返回 null
     */
    private static String findTreeNameField(CodegenTableDO table, List<CodegenColumnDO> columns) {
        if (table.getTreeNameColumnId() == null || CollUtil.isEmpty(columns)) {
            return null;
        }
        return columns.stream()
                .filter(column -> table.getTreeNameColumnId().equals(column.getId()))
                .map(CodegenColumnDO::getJavaField)
                .findFirst()
                .orElse(null);
    }

    /**
     * 用 {@link #DOT} 拼接 i18n key 的各层级。
     *
     * @param parts key 层级，按顺序传入，例如 prefix、field、javaField
     * @return 以点号连接的完整 i18n key
     */
    private static String key(String... parts) {
        return String.join(DOT, parts);
    }

    /**
     * 将驼峰/下划线风格的英文标识转换为可读性更好的英文短语，例如 {@code saleOut -> sale out}。
     *
     * @param name 原始英文标识
     * @return 可读英文文案
     */
    private static String toReadableEn(String name) {
        return StrUtil.blankToDefault(name, "")
                .replaceAll("([A-Z])", " $1")
                .replace('_', ' ')
                .trim()
                .toLowerCase(Locale.ROOT);
    }

}
