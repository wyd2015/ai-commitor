package top.cgio.generate.ui;

import com.intellij.ui.components.JBPasswordField;

import javax.swing.*;

/**
 * 简化的密码字段组件
 */
public class PasswordFieldWithToggle extends JPanel {
    private final JBPasswordField passwordField;

    public PasswordFieldWithToggle() {
        setLayout(new java.awt.BorderLayout());

        // 创建密码字段
        passwordField = new JBPasswordField();
        passwordField.setColumns(20); // 调整列数以匹配其他输入框

        add(passwordField, java.awt.BorderLayout.CENTER);
    }

    /**
     * 获取密码文本
     */
    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    /**
     * 设置密码文本
     */
    public void setPassword(String password) {
        passwordField.setText(password);
    }

    /**
     * 设置提示文本
     */
    public void setPlaceholder(String placeholder) {
        passwordField.putClientProperty("JTextField.placeholderText", placeholder);
    }

    /**
     * 设置字段宽度（列数）
     */
    public void setColumns(int columns) {
        passwordField.setColumns(columns);
    }

    /**
     * 设置是否可编辑
     */
    public void setEditable(boolean editable) {
        passwordField.setEditable(editable);
    }
}