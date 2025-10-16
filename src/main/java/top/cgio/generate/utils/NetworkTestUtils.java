package top.cgio.generate.utils;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 网络连接测试工具类
 */
public class NetworkTestUtils {

    /**
     * 测试HTTPS连接
     */
    public static String testHttpsConnection(String url) {
        OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();

        Request request = new Request.Builder()
            .url(url)
            .header("User-Agent", "AI-Commit-Plugin/1.0")
            .build();

        try (Response response = client.newCall(request).execute()) {
            return "连接成功 - 状态码: " + response.code() + ", 协议: " + response.protocol();
        } catch (java.net.UnknownHostException e) {
            return "DNS解析失败: " + e.getMessage();
        } catch (java.net.ConnectException e) {
            return "连接被拒绝: " + e.getMessage();
        } catch (java.net.SocketTimeoutException e) {
            return "连接超时: " + e.getMessage();
        } catch (java.net.NoRouteToHostException e) {
            return "无法路由到主机: " + e.getMessage();
        } catch (javax.net.ssl.SSLHandshakeException e) {
            return "SSL握手失败: " + e.getMessage();
        } catch (IOException e) {
            return "IO错误: " + e.getMessage();
        } catch (Exception e) {
            return "未知错误: " + e.getClass().getSimpleName() + " - " + e.getMessage();
        }
    }

    /**
     * 测试DeepSeek API连接
     */
    public static String testDeepSeekConnection() {
        return testHttpsConnection("https://api.deepseek.com/v1/chat/completions");
    }

    /**
     * 测试基本HTTPS连接
     */
    public static String testBasicHttps() {
        return testHttpsConnection("https://httpbin.org/get");
    }
}