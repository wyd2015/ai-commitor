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

/**
 * DeepSeek API服务类，负责与DeepSeek模型交互
 * API文档: https://platform.deepseek.com/api-docs/
 */
public class DeepSeekService extends BaseHttpAIService {
    private static final Logger LOG = Logger.getInstance(DeepSeekService.class);
    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String MODEL = "deepseek-chat";

    public DeepSeekService(@NotNull Project project) {
        super(project);
    }

    /**
     * 用于测试连接的构造方法，不需要project参数
     */
    public DeepSeekService() {
        super(null);
    }

    @Override
    @Nullable
    public String generateCommitMessage(@NotNull String changesDescription, @NotNull String format) {
        AppSettings settings = AppSettings.getInstance();
        String apiKey = settings.getApiKey();

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "错误：请先在设置中配置DeepSeek API密钥";
        }

        try {
            String prompt = buildPrompt(changesDescription, format);
            JsonObject response = callApi(prompt);
            return parseCommitMessage(response);
        } catch (Exception e) {
            LOG.error("调用DeepSeek API失败", e);
            return "错误：" + e.getMessage();
        }
    }

    @Override
    @NotNull
    protected String getModel() {
        return MODEL;
    }

    @Override
    @NotNull
    protected String getApiUrl() {
        return DEEPSEEK_API_URL;
    }

    @Override
    @NotNull
    protected JsonObject callApi(@NotNull String prompt) throws IOException {
        AppSettings settings = AppSettings.getInstance();
        String apiKey = settings.getApiKey();
        return callApiWithApiKey(apiKey, prompt);
    }

    /**
     * 调用DeepSeek API
     */
    @NotNull
    private JsonObject callApiWithApiKey(@NotNull String apiKey, @NotNull String prompt) throws IOException {
        LOG.info("开始调用DeepSeek API，模型: " + MODEL);

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", MODEL);
        requestBody.addProperty("max_tokens", 300);
        requestBody.addProperty("temperature", 0.7);
        requestBody.addProperty("stream", false);

        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);
        messages.add(message);
        requestBody.add("messages", messages);

        String jsonBody = gson.toJson(requestBody);
        LOG.debug("请求体: " + jsonBody);

        RequestBody body = RequestBody.create(
            jsonBody,
            MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
            .url(DEEPSEEK_API_URL)
            .header("Authorization", "Bearer " + apiKey.trim())
            .post(body)
            .build();

        LOG.info("发送请求到: " + DEEPSEEK_API_URL);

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
            LOG.error("调用DeepSeek API时发生异常", e);
            throw e;
        }
    }

    /**
     * 获取友好的错误信息
     */
    private String getFriendlyErrorMessage(int statusCode, String errorBody) {
        switch (statusCode) {
            case 400:
                return "请求参数错误，请检查API密钥格式";
            case 401:
                return "API密钥无效，请检查您的DeepSeek API密钥";
            case 403:
                return "API访问被拒绝，请检查密钥权限";
            case 429:
                return "API请求频率过高，请稍后重试";
            case 500:
                return "DeepSeek服务器内部错误，请稍后重试";
            case 503:
                return "DeepSeek服务暂时不可用，请稍后重试";
            default:
                return "API调用失败: " + statusCode + " - " + errorBody;
        }
    }

    /**
     * 解析DeepSeek响应中的提交信息
     */
    @Nullable
    private String parseCommitMessage(@NotNull JsonObject response) {
        try {
            JsonArray choices = response.getAsJsonArray("choices");
            if (choices == null || choices.size() == 0) {
                return "错误：API响应中没有返回结果";
            }

            JsonObject firstChoice = choices.get(0).getAsJsonObject();
            JsonObject message = firstChoice.getAsJsonObject("message");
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
            LOG.error("解析DeepSeek响应失败", e);
            return "错误：解析响应失败 - " + e.getMessage();
        }
    }

    @Override
    @Nullable
    public String testConnection() {
        AppSettings settings = AppSettings.getInstance();
        String apiKey = settings.getApiKey();

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "请先配置API密钥";
        }

        LOG.info("开始测试DeepSeek API连接");

        try {
            JsonObject requestBody = createTestRequestBody();
            String jsonBody = gson.toJson(requestBody);
            LOG.debug("测试连接请求体: " + jsonBody);

            RequestBody body = RequestBody.create(
                jsonBody,
                MediaType.get("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                .url(DEEPSEEK_API_URL)
                .header("Authorization", "Bearer " + apiKey.trim())
                .post(body)
                .build();

            LOG.info("发送测试连接请求到: " + DEEPSEEK_API_URL);

            try (Response response = client.newCall(request).execute()) {
                int statusCode = response.code();
                LOG.info("测试连接响应状态码: " + statusCode);

                if (response.isSuccessful()) {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    LOG.debug("测试连接响应: " + responseBody);

                    // 尝试解析响应确保格式正确
                    try {
                        JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                        JsonArray choices = jsonResponse.getAsJsonArray("choices");
                        if (choices != null && choices.size() > 0) {
                            return "连接成功！DeepSeek API工作正常。";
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
        } catch (java.net.UnknownHostException e) {
            LOG.error("无法解析主机名", e);
            return "连接失败：无法解析DeepSeek服务器地址，请检查网络连接和DNS设置";
        } catch (java.net.SocketTimeoutException e) {
            LOG.error("连接超时", e);
            return "连接失败：请求超时(" + TIMEOUT_SECONDS + "秒)，请检查网络连接或稍后重试";
        } catch (java.net.NoRouteToHostException e) {
            LOG.error("无法路由到主机", e);
            return "连接失败：无法访问DeepSeek服务器，请检查网络连接或防火墙设置";
        } catch (java.net.ConnectException e) {
            LOG.error("连接被拒绝", e);
            return "连接失败：服务器连接被拒绝，请检查网络设置";
        } catch (javax.net.ssl.SSLHandshakeException e) {
            LOG.error("SSL/TLS握手错误", e);
            return "连接失败：SSL/TLS协议错误，请检查JDK版本或网络代理设置";
        } catch (java.io.IOException e) {
            LOG.error("网络IO错误", e);
            return "连接失败：网络错误 - " + e.getMessage();
        } catch (Exception e) {
            LOG.error("测试连接时发生未知异常", e);
            return "连接失败：" + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }
}