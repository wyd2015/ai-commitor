package top.cgio.generate.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import okhttp3.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.cgio.generate.settings.AppSettings;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Ollama API服务类，负责与Ollama本地模型交互
 * API文档: https://github.com/ollama/ollama/blob/main/docs/api.md
 */
public class OllamaService implements AIService {
    private static final Logger LOG = Logger.getInstance(OllamaService.class);
    private static final String DEFAULT_OLLAMA_URL = "http://localhost:11434/api/chat";
    private static final String DEFAULT_MODEL = "llama3.1";
    private static final int TIMEOUT_SECONDS = 60;

    private final OkHttpClient client;
    private final Gson gson;
    private final Project project;

    public OllamaService(@NotNull Project project) {
        this.project = project;
        this.client = createOkHttpClient();
        this.gson = new Gson();
    }

    /**
     * 用于测试连接的构造方法，不需要project参数
     */
    public OllamaService() {
        this.project = null;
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
     * 获取Ollama服务URL
     */
    private String getOllamaUrl() {
        AppSettings settings = AppSettings.getInstance();
        String customUrl = settings.getOllamaUrl();
        return customUrl != null && !customUrl.trim().isEmpty() ? customUrl : DEFAULT_OLLAMA_URL;
    }

    /**
     * 获取Ollama模型名称
     */
    private String getOllamaModel() {
        AppSettings settings = AppSettings.getInstance();
        String customModel = settings.getOllamaModel();
        return customModel != null && !customModel.trim().isEmpty() ? customModel : DEFAULT_MODEL;
    }

    @Override
    @Nullable
    public String generateCommitMessage(@NotNull String changesDescription, @NotNull String format) {
        try {
            String prompt = buildPrompt(changesDescription, format);
            JsonObject response = callOllama(prompt);
            return parseCommitMessage(response);
        } catch (Exception e) {
            LOG.error("调用Ollama API失败", e);
            return "错误：" + e.getMessage();
        }
    }

    /**
     * 构建发送给Ollama的提示词
     */
    @NotNull
    private String buildPrompt(@NotNull String changesDescription, @NotNull String format) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("你是一个专业的Git提交信息生成助手。请根据下面的代码变更内容，生成简洁、清晰的提交信息。\n\n");
        prompt.append("变更内容：\n");
        prompt.append(changesDescription);
        prompt.append("\n\n");

        switch (format.toLowerCase()) {
            case "conventional":
                prompt.append("请使用Conventional Commits格式生成提交信息：\n");
                prompt.append("格式：\n");
                prompt.append("<type>(<scope>): <description>\n\n");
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
     * 调用Ollama API
     */
    @NotNull
    private JsonObject callOllama(@NotNull String prompt) throws IOException {
        String ollamaUrl = getOllamaUrl();
        String model = getOllamaModel();
        LOG.info("开始调用Ollama API，模型: " + model + ", URL: " + ollamaUrl);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", model);
        requestBody.addProperty("stream", false);

        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);
        messages.add(message);
        requestBody.add("messages", messages);

        // 添加常用参数以获得更好的输出
        JsonObject options = new JsonObject();
        options.addProperty("temperature", 0.7);
        options.addProperty("num_predict", 500);
        requestBody.add("options", options);

        String jsonBody = gson.toJson(requestBody);
        LOG.debug("请求体: " + jsonBody);

        RequestBody body = RequestBody.create(
            jsonBody,
            MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
            .url(ollamaUrl)
            .post(body)
            .build();

        LOG.info("发送请求到: " + ollamaUrl);

        try (Response response = client.newCall(request).execute()) {
            LOG.info("响应状态码: " + response.code());

            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "未知错误";
                LOG.error("API调用失败 - 状态码: " + response.code() + ", 错误: " + errorBody);

                // 提供更友好的错误信息
                String friendlyError = getFriendlyErrorMessage(response.code(), errorBody);
                throw new IOException(friendlyError);
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("响应体为空");
            }

            String responseString = responseBody.string();
            LOG.debug("响应内容: " + responseString);

            JsonObject jsonResponse = gson.fromJson(responseString, JsonObject.class);
            if (jsonResponse == null) {
                throw new IOException("无法解析响应JSON");
            }

            return jsonResponse;
        } catch (Exception e) {
            LOG.error("调用Ollama API时发生异常", e);
            throw e;
        }
    }

    /**
     * 获取友好的错误信息
     */
    private String getFriendlyErrorMessage(int statusCode, String errorBody) {
        switch (statusCode) {
            case 400:
                return "请求参数错误，请检查模型名称和配置";
            case 404:
                return "Ollama服务未找到，请确保Ollama已启动且URL配置正确";
            case 500:
                return "Ollama服务器内部错误，请检查模型是否已下载";
            default:
                if (errorBody.contains("Connection refused")) {
                    return "无法连接到Ollama服务，请确保Ollama已启动并且地址配置正确";
                } else if (errorBody.contains("model not found")) {
                    return "指定的模型不存在，请确保模型已下载到Ollama";
                } else {
                    return "API调用失败: " + statusCode + " - " + errorBody;
                }
        }
    }

    /**
     * 解析Ollama响应中的提交信息
     */
    @Nullable
    private String parseCommitMessage(@NotNull JsonObject response) {
        try {
            JsonObject message = response.getAsJsonObject("message");
            if (message == null) {
                return "错误：无法解析API响应格式";
            }

            String content = message.get("content").getAsString();
            if (content == null || content.trim().isEmpty()) {
                return "错误：返回的提交信息为空";
            }

            // 清理和格式化返回的提交信息
            return cleanCommitMessage(content);
        } catch (Exception e) {
            LOG.error("解析Ollama响应失败", e);
            return "错误：解析响应失败 - " + e.getMessage();
        }
    }

    /**
     * 清理提交信息
     */
    @NotNull
    private String cleanCommitMessage(@NotNull String rawMessage) {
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

    @Override
    @Nullable
    public String testConnection() {
        LOG.info("开始测试Ollama API连接");

        try {
            String ollamaUrl = getOllamaUrl();
            String model = getOllamaModel();

            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", model);
            requestBody.addProperty("stream", false);

            JsonArray messages = new JsonArray();
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", "Hi");
            messages.add(message);
            requestBody.add("messages", messages);

            JsonObject options = new JsonObject();
            options.addProperty("temperature", 0.7);
            options.addProperty("num_predict", 5);
            requestBody.add("options", options);

            String jsonBody = gson.toJson(requestBody);
            LOG.debug("测试连接请求体: " + jsonBody);

            RequestBody body = RequestBody.create(
                jsonBody,
                MediaType.get("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                .url(ollamaUrl)
                .post(body)
                .build();

            LOG.info("发送测试连接请求到: " + ollamaUrl);

            try (Response response = client.newCall(request).execute()) {
                int statusCode = response.code();
                LOG.info("测试连接响应状态码: " + statusCode);

                if (response.isSuccessful()) {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    LOG.debug("测试连接响应: " + responseBody);

                    // 尝试解析响应确保格式正确
                    try {
                        JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                        JsonObject messageObj = jsonResponse.getAsJsonObject("message");
                        if (messageObj != null) {
                            return "连接成功！Ollama服务工作正常，模型：" + model;
                        } else {
                            return "连接成功，但响应格式异常";
                        }
                    } catch (Exception e) {
                        LOG.error("解析测试响应失败", e);
                        return "连接成功，但响应解析失败";
                    }
                } else {
                    String errorBody = response.body() != null ? response.body().string() : "未知错误";
                    LOG.error("测试连接失败 - 状态码: " + statusCode + ", 错误: " + errorBody);

                    String friendlyError = getFriendlyErrorMessage(statusCode, errorBody);
                    return "连接失败：" + friendlyError;
                }
            }
        } catch (java.net.ConnectException e) {
            LOG.error("连接被拒绝", e);
            return "连接失败：无法连接到Ollama服务，请确保Ollama已启动并且地址配置正确";
        } catch (java.net.SocketTimeoutException e) {
            LOG.error("连接超时", e);
            return "连接失败：请求超时(" + TIMEOUT_SECONDS + "秒)，请检查网络连接或模型响应时间";
        } catch (java.net.UnknownHostException e) {
            LOG.error("无法解析主机名", e);
            return "连接失败：无法解析Ollama服务器地址，请检查URL配置";
        } catch (java.io.IOException e) {
            LOG.error("网络IO错误", e);
            return "连接失败：网络错误 - " + e.getMessage();
        } catch (Exception e) {
            LOG.error("测试连接时发生未知异常", e);
            return "连接失败：" + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }
}