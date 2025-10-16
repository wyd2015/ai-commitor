package top.cgio.generate.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.options.ConfigurationException;
import com.intellij.openapi.util.NlsContexts;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;
import top.cgio.generate.services.AIService;
import top.cgio.generate.services.AIServiceFactory;
import top.cgio.generate.ui.PasswordFieldWithToggle;
import top.cgio.generate.utils.NetworkTestUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 插件设置配置界面
 */
public class AppSettingsConfigurable implements Configurable {

    private PasswordFieldWithToggle apiKeyField;
    private JComboBox<String> apiProviderComboBox;
    private JComboBox<String> defaultFormatComboBox;
    private JBTextField maxTokensField;
    private JBTextField temperatureField;

    // Ollama相关组件
    private JBTextField ollamaUrlField;
    private JBTextField ollamaModelField;
    private JPanel ollamaPanel;

    // 动态配置面板容器
    private JPanel dynamicConfigPanel;

    private JButton testConnectionButton;
    private JButton networkDiagnosisButton;
    private JBLabel connectionStatusLabel;
    private JBLabel networkStatusLabel;
    private JPanel mainPanel;

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public @NlsContexts.ConfigurableName String getDisplayName() {
        return "AI Commitor";
    }

    @Override
    public @Nullable JComponent createComponent() {
        // 创建组件
        apiProviderComboBox = new JComboBox<>(AIServiceFactory.getSupportedProviders());
        apiProviderComboBox.setToolTipText("选择AI服务提供商");
        apiProviderComboBox.addActionListener(e -> updateApiKeyFieldVisibility());

        apiKeyField = new PasswordFieldWithToggle();
        apiKeyField.setColumns(30);
        updateApiKeyFieldPlaceholder();

        defaultFormatComboBox = new JComboBox<>(new String[]{"conventional", "simple"});
        defaultFormatComboBox.setToolTipText("选择默认的提交信息格式");

        maxTokensField = new JBTextField(10);
        maxTokensField.setText("300");
        maxTokensField.setToolTipText("生成提交信息的最大token数");

        temperatureField = new JBTextField(10);
        temperatureField.setText("0.7");
        temperatureField.setToolTipText("控制生成内容的随机性 (0.0-1.0)");

        // Ollama相关组件
        ollamaUrlField = new JBTextField(30);
        ollamaUrlField.setText("http://localhost:11434/api/chat");
        ollamaUrlField.setToolTipText("Ollama服务地址");

        ollamaModelField = new JBTextField(20);
        ollamaModelField.setText("llama3.1");
        ollamaModelField.setToolTipText("Ollama模型名称");

        testConnectionButton = new JButton("测试连接");
        testConnectionButton.addActionListener(new TestConnectionListener());

        networkDiagnosisButton = new JButton("网络诊断");
        networkDiagnosisButton.addActionListener(new NetworkDiagnosisListener());

        connectionStatusLabel = new JBLabel("未测试");
        connectionStatusLabel.setBorder(JBUI.Borders.empty(5));

        networkStatusLabel = new JBLabel("未诊断");
        networkStatusLabel.setBorder(JBUI.Borders.empty(5));

        // 创建Ollama面板
        ollamaPanel = createOllamaPanel();

        // 创建主面板，使用GridBagLayout实现左对齐
        mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // API提供商选择
        String[] providers = AIServiceFactory.getSupportedProviders();
        String[] displayNames = new String[providers.length];
        for (int i = 0; i < providers.length; i++) {
            displayNames[i] = AIServiceFactory.getProviderDisplayName(providers[i]);
        }
        apiProviderComboBox.setModel(new DefaultComboBoxModel<>(displayNames));

        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(new JBLabel("服务提供商："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(apiProviderComboBox, gbc);

        // 动态配置面板（API密钥或Ollama配置）
        dynamicConfigPanel = new JPanel(new BorderLayout());
        JPanel apiKeyPanel = createApiKeyPanel();
        dynamicConfigPanel.add(apiKeyPanel, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JBLabel(""), gbc); // 空标签用于占位

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(dynamicConfigPanel, gbc);

        // 默认格式
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JBLabel("默认格式："), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(defaultFormatComboBox, gbc);

        // 最大Token数
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JBLabel("最大Token数："), gbc);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(maxTokensField, gbc);

        // Temperature
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JBLabel("Temperature："), gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(temperatureField, gbc);

        // 连接测试面板
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(createConnectionTestPanel(), gbc);

        // 填充剩余空间
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(new JPanel(), gbc);

        // 初始化字段可见性
        updateApiKeyFieldVisibility();

        return mainPanel;
    }


    /**
     * 创建API密钥面板
     */
    private JPanel createApiKeyPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JBLabel("API 密钥："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(apiKeyField, gbc);

        return panel;
    }

    /**
     * 创建Ollama配置面板
     */
    private JPanel createOllamaPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Ollama服务地址
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JBLabel("Ollama服务地址："), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(ollamaUrlField, gbc);

        // Ollama模型ID
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JBLabel("Ollama模型ID："), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(ollamaModelField, gbc);

        return panel;
    }

    /**
     * 更新API密钥字段可见性
     */
    private void updateApiKeyFieldVisibility() {
        String selectedProvider = getSelectedProvider();
        boolean isOllama = "ollama".equalsIgnoreCase(selectedProvider);

        // 清空动态配置面板
        dynamicConfigPanel.removeAll();

        if (isOllama) {
            // 显示Ollama配置面板
            dynamicConfigPanel.add(ollamaPanel, BorderLayout.CENTER);
        } else {
            // 显示API密钥面板
            JPanel apiKeyPanel = createApiKeyPanel();
            dynamicConfigPanel.add(apiKeyPanel, BorderLayout.CENTER);
        }

        // 刷新面板
        dynamicConfigPanel.revalidate();
        dynamicConfigPanel.repaint();

        // 更新API密钥字段提示
        updateApiKeyFieldPlaceholder();
    }


    /**
     * 获取选中的提供商
     */
    private String getSelectedProvider() {
        int selectedIndex = apiProviderComboBox.getSelectedIndex();
        String[] providers = AIServiceFactory.getSupportedProviders();
        return selectedIndex >= 0 && selectedIndex < providers.length ? providers[selectedIndex] : "deepseek";
    }

    /**
     * 更新API密钥字段提示
     */
    private void updateApiKeyFieldPlaceholder() {
        String selectedProvider = getSelectedProvider();
        String placeholder = AIServiceFactory.getApiKeyPlaceholder(selectedProvider);
        apiKeyField.setPlaceholder(placeholder);
    }


    /**
     * 创建连接测试面板
     */
    private JPanel createConnectionTestPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 第一行：API连接测试
        JPanel apiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        apiPanel.add(testConnectionButton);
        apiPanel.add(connectionStatusLabel);

        // 第二行：网络诊断
        JPanel networkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        networkPanel.add(networkDiagnosisButton);
        networkPanel.add(networkStatusLabel);

        JPanel combinedPanel = new JPanel();
        combinedPanel.setLayout(new BoxLayout(combinedPanel, BoxLayout.Y_AXIS));
        combinedPanel.add(apiPanel);
        combinedPanel.add(networkPanel);

        panel.add(combinedPanel, BorderLayout.WEST);

        return panel;
    }

    @Override
    public boolean isModified() {
        AppSettings settings = AppSettings.getInstance();
        return !getSelectedProvider().equals(settings.getApiProvider()) ||
               !apiKeyField.getPassword().equals(settings.getApiKey()) ||
               !defaultFormatComboBox.getSelectedItem().equals(settings.getDefaultFormat()) ||
               !maxTokensField.getText().equals(String.valueOf(settings.getMaxTokens())) ||
               !temperatureField.getText().equals(String.valueOf(settings.getTemperature())) ||
               !ollamaUrlField.getText().equals(settings.getOllamaUrl()) ||
               !ollamaModelField.getText().equals(settings.getOllamaModel());
    }

    @Override
    public void apply() throws ConfigurationException {
        AppSettings settings = AppSettings.getInstance();

        // 验证输入
        try {
            int maxTokens = Integer.parseInt(maxTokensField.getText());
            if (maxTokens < 1 || maxTokens > 1000) {
                throw new ConfigurationException("最大Token数必须在1-1000之间");
            }
            settings.setMaxTokens(maxTokens);
        } catch (NumberFormatException e) {
            throw new ConfigurationException("最大Token数必须是数字");
        }

        try {
            double temperature = Double.parseDouble(temperatureField.getText());
            if (temperature < 0.0 || temperature > 1.0) {
                throw new ConfigurationException("Temperature必须在0.0-1.0之间");
            }
            settings.setTemperature(temperature);
        } catch (NumberFormatException e) {
            throw new ConfigurationException("Temperature必须是数字");
        }

        // 保存设置
        settings.setApiProvider(getSelectedProvider());
        settings.setApiKey(apiKeyField.getPassword());
        settings.setDefaultFormat((String) defaultFormatComboBox.getSelectedItem());
        settings.setOllamaUrl(ollamaUrlField.getText().trim());
        settings.setOllamaModel(ollamaModelField.getText().trim());
    }

    @Override
    public void reset() {
        AppSettings settings = AppSettings.getInstance();

        // 设置API提供商
        String[] providers = AIServiceFactory.getSupportedProviders();
        String[] displayNames = new String[providers.length];
        int selectedProviderIndex = 0;
        for (int i = 0; i < providers.length; i++) {
            displayNames[i] = AIServiceFactory.getProviderDisplayName(providers[i]);
            if (providers[i].equals(settings.getApiProvider())) {
                selectedProviderIndex = i;
            }
        }
        apiProviderComboBox.setModel(new DefaultComboBoxModel<>(displayNames));
        apiProviderComboBox.setSelectedIndex(selectedProviderIndex);

        apiKeyField.setPassword(settings.getApiKey());
        defaultFormatComboBox.setSelectedItem(settings.getDefaultFormat());
        maxTokensField.setText(String.valueOf(settings.getMaxTokens()));
        temperatureField.setText(String.valueOf(settings.getTemperature()));
        ollamaUrlField.setText(settings.getOllamaUrl());
        ollamaModelField.setText(settings.getOllamaModel());
        connectionStatusLabel.setText("未测试");
        networkStatusLabel.setText("未诊断");

        // 更新字段可见性
        updateApiKeyFieldVisibility();
    }

    @Override
    public void disposeUIResources() {
        mainPanel = null;
    }

    /**
     * 测试连接监听器
     */
    private class TestConnectionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            testConnectionButton.setEnabled(false);
            connectionStatusLabel.setText("正在测试连接...");

            SwingWorker<String, Void> worker = new SwingWorker<>() {
                @Override
                protected String doInBackground() throws Exception {
                    // 临时保存当前API密钥
                    String tempApiKey = apiKeyField.getPassword();
                    AppSettings settings = AppSettings.getInstance();
                    String originalApiKey = settings.getApiKey();

                    try {
                        // 临时设置API密钥进行测试
                        settings.setApiKey(tempApiKey);

                        // 创建测试服务（使用无参构造方法）
                        AIService testService = AIServiceFactory.createAIService(null);

                        return testService.testConnection();
                    } finally {
                        // 恢复原始API密钥
                        settings.setApiKey(originalApiKey);
                    }
                }

                @Override
                protected void done() {
                    try {
                        String result = get();
                        if (result.contains("连接成功") || result.contains("工作正常")) {
                            connectionStatusLabel.setText("✓ " + result);
                            connectionStatusLabel.setForeground(new Color(0, 128, 0));
                        } else {
                            connectionStatusLabel.setText("✗ " + result);
                            connectionStatusLabel.setForeground(new Color(128, 0, 0));
                        }
                    } catch (Exception e) {
                        connectionStatusLabel.setText("✗ 测试失败：" + e.getMessage());
                        connectionStatusLabel.setForeground(new Color(128, 0, 0));
                    } finally {
                        testConnectionButton.setEnabled(true);
                    }
                }
            };

            worker.execute();
        }
    }

    /**
     * 网络诊断监听器
     */
    private class NetworkDiagnosisListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            networkDiagnosisButton.setEnabled(false);
            networkStatusLabel.setText("正在诊断网络连接...");

            SwingWorker<String, Void> worker = new SwingWorker<>() {
                @Override
                protected String doInBackground() throws Exception {
                    StringBuilder result = new StringBuilder();

                    // 测试基本HTTPS连接
                    result.append("测试基本HTTPS: ");
                    String basicResult = NetworkTestUtils.testBasicHttps();
                    result.append(basicResult).append("\n");

                    // 测试DeepSeek API连接
                    result.append("测试DeepSeek API: ");
                    String deepseekResult = NetworkTestUtils.testDeepSeekConnection();
                    result.append(deepseekResult).append("\n");

                    // 提供诊断建议
                    if (basicResult.contains("成功") && deepseekResult.contains("成功")) {
                        result.append("✓ 网络连接正常，问题可能是API密钥或服务端限制");
                    } else if (basicResult.contains("成功") && !deepseekResult.contains("成功")) {
                        result.append("⚠ 基本网络正常，但DeepSeek服务不可达，可能是防火墙或代理问题");
                    } else if (!basicResult.contains("成功")) {
                        result.append("✗ 基本网络连接失败，请检查网络设置");
                    }

                    return result.toString();
                }

                @Override
                protected void done() {
                    try {
                        String result = get();
                        // 显示多行结果
                        String[] lines = result.split("\n");
                        StringBuilder displayText = new StringBuilder();

                        for (String line : lines) {
                            if (line.contains("成功") || line.contains("✓")) {
                                displayText.append("✓ ").append(line).append("\n");
                            } else if (line.contains("⚠")) {
                                displayText.append("⚠ ").append(line).append("\n");
                            } else if (line.contains("✗") || line.contains("失败") || line.contains("错误")) {
                                displayText.append("✗ ").append(line).append("\n");
                            } else {
                                displayText.append("• ").append(line).append("\n");
                            }
                        }

                        networkStatusLabel.setText("<html><body style='width: 400px'>" +
                                                displayText.toString().replace("\n", "<br>") + "</body></html>");
                        networkStatusLabel.setForeground(new Color(0, 0, 0));
                    } catch (Exception e) {
                        networkStatusLabel.setText("✗ 诊断失败：" + e.getMessage());
                        networkStatusLabel.setForeground(new Color(128, 0, 0));
                    } finally {
                        networkDiagnosisButton.setEnabled(true);
                    }
                }
            };

            worker.execute();
        }
    }
}