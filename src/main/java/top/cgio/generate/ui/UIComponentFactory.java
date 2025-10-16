package top.cgio.generate.ui;

import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;
import top.cgio.generate.services.AIServiceFactory;

import javax.swing.*;
import java.awt.*;

/**
 * UI组件工厂类，用于创建常用的UI组件
 */
public class UIComponentFactory {

    /**
     * 创建带有标准边距的标签
     */
    public static JBLabel createLabel(String text) {
        JBLabel label = new JBLabel(text);
        label.setBorder(JBUI.Borders.empty(5));
        return label;
    }

    /**
     * 创建带有工具提示的文本字段
     */
    public static JBTextField createTextField(int columns, String tooltip) {
        JBTextField field = new JBTextField(columns);
        if (tooltip != null && !tooltip.trim().isEmpty()) {
            field.setToolTipText(tooltip);
        }
        return field;
    }

    /**
     * 创建API提供商选择下拉框
     */
    public static JComboBox<String> createApiProviderComboBox() {
        String[] providers = AIServiceFactory.getSupportedProviders();
        String[] displayNames = new String[providers.length];
        for (int i = 0; i < providers.length; i++) {
            displayNames[i] = AIServiceFactory.getProviderDisplayName(providers[i]);
        }
        JComboBox<String> comboBox = new JComboBox<>(displayNames);
        comboBox.setToolTipText("选择AI服务提供商");
        return comboBox;
    }

    /**
     * 创建提交信息格式选择下拉框
     */
    public static JComboBox<String> createFormatComboBox() {
        JComboBox<String> comboBox = new JComboBox<>(new String[]{"conventional", "simple"});
        comboBox.setToolTipText("选择默认的提交信息格式");
        return comboBox;
    }

    /**
     * 创建带标准布局的表单行
     */
    public static JPanel createFormRow(String labelText, JComponent field) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JBLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);

        return panel;
    }

    /**
     * 创建连接测试面板
     */
    public static JPanel createConnectionTestPanel(JButton testButton, JButton diagnoseButton,
                                                   JBLabel statusLabel, JBLabel networkStatusLabel) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // 第一行：API连接测试
        JPanel apiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        apiPanel.add(testButton);
        apiPanel.add(statusLabel);

        // 第二行：网络诊断
        JPanel networkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        networkPanel.add(diagnoseButton);
        networkPanel.add(networkStatusLabel);

        JPanel combinedPanel = new JPanel();
        combinedPanel.setLayout(new BoxLayout(combinedPanel, BoxLayout.Y_AXIS));
        combinedPanel.add(apiPanel);
        combinedPanel.add(networkPanel);

        panel.add(combinedPanel, BorderLayout.WEST);

        return panel;
    }

    /**
     * 创建垂直间距
     */
    public static Component createVerticalStrut(int height) {
        return Box.createVerticalStrut(height);
    }

    /**
     * 创建填充面板
     */
    public static JPanel createFillPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        return panel;
    }
}