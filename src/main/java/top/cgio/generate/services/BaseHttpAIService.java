package top.cgio.generate.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import okhttp3.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * AI服务基础实现类，包含通用的HTTP客户端和提示词构建逻辑
 */
public abstract class BaseHttpAIService implements AIService {
    protected static final Logger LOG = Logger.getInstance(BaseHttpAIService.class);
    protected static final int TIMEOUT_SECONDS = 30;

    protected final OkHttpClient client;
    protected final Gson gson;
    protected final Project project;

    protected BaseHttpAIService(@Nullable Project project) {
        this.project = project;
        this.client = createOkHttpClient();
        this.gson = new Gson();
    }

    /**
     * 创建并配置OkHttpClient
     */
    private OkHttpClient createOkHttpClient() {
        return new OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(chain -> {
                Request original = chain.request();
                Request.Builder builder = original.newBuilder()
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("User-Agent", "AI-Commit-Plugin/1.0")
                    .method(original.method(), original.body());
                return chain.proceed(builder.build());
            })
            .build();
    }

    /**
     * 构建发送给AI的提示词
     */
    @NotNull
    protected String buildPrompt(@NotNull String changesDescription, @NotNull String format) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("你是一个专业的Git提交信息生成助手。请根据下面的代码变更内容，生成简洁、清晰的提交信息。\n\n");
        prompt.append("变更内容：\n");
        prompt.append(changesDescription);
        prompt.append("\n\n");

        switch (format.toLowerCase()) {
            case "conventional":
                prompt.append("请使用Conventional Commits格式生成提交信息：\n");
                prompt.append("格式：\n");
                prompt.append("<type>(<scope>): <description>\n");
                prompt.append("如果只有一个文件变更，保持简洁，只需一行即可。\n");
                prompt.append("如果有多个文件变更，可以添加简单的说明，每个文件一行。\n\n");
                prompt.append("类型：feat（新功能）、fix（修复）、docs（文档）、style（格式）、refactor（重构）、test（测试）、chore（构建过程或辅助工具的变动）\n\n");
                break;
            case "simple":
                prompt.append("请生成简洁的提交信息：\n");
                prompt.append("格式：\n");
                prompt.append("第一行：简短描述（不超过50个字符）\n");
                prompt.append("空行\n");
                prompt.append("详细说明（可选）：\n");
                prompt.append("- 如果只有一个文件变更，保持一行简洁说明即可\n");
                prompt.append("- 如果有多个文件变更，每个文件一行简要说明\n");
                prompt.append("- 避免过多的技术细节，重点说明变更内容\n\n");
                break;
            default:
                prompt.append("请生成简洁明了的提交信息：\n");
                prompt.append("第一行：主要变更概述（不超过50个字符）\n");
                prompt.append("空行\n");
                prompt.append("详细说明（可选）：\n");
                prompt.append("- 单个文件变更：保持一行简要说明\n");
                prompt.append("- 多个文件变更：每个文件一行简要说明\n\n");
        }

        prompt.append("要求：\n");
        prompt.append("1. 生成简洁的提交信息，避免过于详细的技术描述\n");
        prompt.append("2. 使用中文，语言要专业且简洁\n");
        prompt.append("3. 第一行要简洁明了，概括主要变更\n");
        prompt.append("4. 根据文件数量调整详细程度：\n");
        prompt.append("   - 单个文件：保持简洁，只需简要说明修改内容\n");
        prompt.append("   - 多个文件：每个文件一行简要说明\n");
        prompt.append("5. 避免使用'添加了'、'更新了'、'修复了'这类词汇，而是直接说明修改了什么内容\n");
        prompt.append("6. 具体说明变更内容，比如：\n");
        prompt.append("   - 不要说'添加了登录验证'，而是说'添加用户名密码验证'\n");
        prompt.append("   - 不要说'更新了用户服务'，而是说'修复用户注册逻辑'\n");
        prompt.append("   - 不要说'添加了配置文件'，而是说'配置数据库连接参数'\n");
        prompt.append("7. 只返回提交信息，不要包含其他解释");

        return prompt.toString();
    }

    /**
     * 清理提交信息
     */
    @NotNull
    protected String cleanCommitMessage(@NotNull String rawMessage) {
        // 移除可能的引号
        String cleaned = rawMessage.trim();

        // 移除开头和结尾的引号
        if ((cleaned.startsWith("\"") && cleaned.endsWith("\"")) ||
            (cleaned.startsWith("'") && cleaned.endsWith("'"))) {
            cleaned = cleaned.substring(1, cleaned.length() - 1);
        }

        // 移除多余的空行
        cleaned = cleaned.replaceAll("\\n\\s*\\n", "\n\n");

        // 移除首尾空白
        cleaned = cleaned.trim();

        // 检查是否包含"错误"、"失败"等关键词
        if (cleaned.toLowerCase().contains("错误") ||
            cleaned.toLowerCase().contains("失败") ||
            cleaned.toLowerCase().contains("error")) {
            return "生成提交信息时出现问题：" + cleaned;
        }

        return cleaned;
    }

    /**
     * 创建测试连接的请求体
     */
    @NotNull
    protected JsonObject createTestRequestBody() {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", getModel());
        requestBody.addProperty("max_tokens", 5);
        requestBody.addProperty("temperature", 0.7);
        requestBody.addProperty("stream", false);

        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", "Hi");
        messages.add(message);
        requestBody.add("messages", messages);

        return requestBody;
    }

    /**
     * 获取模型名称 - 由子类实现
     */
    @NotNull
    protected abstract String getModel();

    /**
     * 获取API URL - 由子类实现
     */
    @NotNull
    protected abstract String getApiUrl();

    /**
     * 执行API调用 - 由子类实现
     */
    @NotNull
    protected abstract JsonObject callApi(@NotNull String prompt) throws IOException;
}