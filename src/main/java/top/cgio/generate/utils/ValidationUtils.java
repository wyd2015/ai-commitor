package top.cgio.generate.utils;

import com.intellij.openapi.options.ConfigurationException;

/**
 * 验证工具类，用于设置界面的输入验证
 */
public class ValidationUtils {

    /**
     * 验证并解析最大Token数
     */
    public static int validateMaxTokens(String text) throws ConfigurationException {
        try {
            int maxTokens = Integer.parseInt(text);
            if (maxTokens < 1 || maxTokens > 1000) {
                throw new ConfigurationException("最大Token数必须在1-1000之间");
            }
            return maxTokens;
        } catch (NumberFormatException e) {
            throw new ConfigurationException("最大Token数必须是数字");
        }
    }

    /**
     * 验证并解析Temperature
     */
    public static double validateTemperature(String text) throws ConfigurationException {
        try {
            double temperature = Double.parseDouble(text);
            if (temperature < 0.0 || temperature > 1.0) {
                throw new ConfigurationException("Temperature必须在0.0-1.0之间");
            }
            return temperature;
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Temperature必须是数字");
        }
    }

    /**
     * 验证字符串是否为空或空白
     */
    public static boolean isEmptyOrWhitespace(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 验证URL格式
     */
    public static boolean isValidUrl(String url) {
        if (isEmptyOrWhitespace(url)) {
            return false;
        }
        return url.startsWith("http://") || url.startsWith("https://");
    }

    /**
     * 验证模型名称
     */
    public static boolean isValidModelName(String model) {
        return !isEmptyOrWhitespace(model) && model.trim().length() > 0;
    }
}