package top.cgio.generate.services;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * AI服务接口，支持多种AI提供商
 */
public interface AIService {

    /**
     * 生成Git提交信息
     * @param changesDescription 代码变更描述
     * @param format 提交信息格式 (conventional, simple, custom)
     * @return 生成的提交信息
     */
    @Nullable
    String generateCommitMessage(@NotNull String changesDescription, @NotNull String format);

    /**
     * 测试API连接
     * @return 连接测试结果
     */
    @Nullable
    String testConnection();
}