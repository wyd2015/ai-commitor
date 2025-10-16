package top.cgio.generate.services;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.cgio.generate.settings.AppSettings;

/**
 * AI服务工厂类，负责创建不同AI服务实例
 */
public class AIServiceFactory {
    private static final Logger LOG = Logger.getInstance(AIServiceFactory.class);

    /**
     * 创建AI服务实例
     * @param project 项目实例，可以为null（用于测试连接）
     * @return AI服务实例
     */
    @NotNull
    public static AIService createAIService(@Nullable Project project) {
        AppSettings settings = AppSettings.getInstance();
        String provider = settings.getApiProvider();

        LOG.info("创建AI服务实例，提供商: " + provider);

        switch (provider.toLowerCase()) {
            case "ollama":
                return project != null ? new OllamaService(project) : new OllamaService();
            case "deepseek":
            default:
                return project != null ? new DeepSeekService(project) : new DeepSeekService();
        }
    }

    /**
     * 获取支持的AI服务提供商列表
     * @return 支持的提供商列表
     */
    @NotNull
    public static String[] getSupportedProviders() {
        return new String[]{"deepseek", "ollama"};
    }

    /**
     * 获取提供商的显示名称
     * @param provider 提供商代码
     * @return 显示名称
     */
    @NotNull
    public static String getProviderDisplayName(@NotNull String provider) {
        if ("deepseek".equalsIgnoreCase(provider)) {
            return "DeepSeek (免费在线)";
        } else if ("ollama".equalsIgnoreCase(provider)) {
            return "Ollama (本地部署)";
        }
        return "未知提供商";
    }

    /**
     * 获取提供商的API密钥提示文本
     * @param provider 提供商代码
     * @return API密钥提示文本
     */
    @NotNull
    public static String getApiKeyPlaceholder(@NotNull String provider) {
        if ("deepseek".equalsIgnoreCase(provider)) {
            return "sk-...";
        } else if ("ollama".equalsIgnoreCase(provider)) {
            return "无需API密钥（本地模型）";
        }
        return "请输入API密钥";
    }

    /**
     * 检查提供商是否需要API密钥
     * @param provider 提供商代码
     * @return 是否需要API密钥
     */
    public static boolean needsApiKey(@NotNull String provider) {
        return !"ollama".equalsIgnoreCase(provider);
    }
}