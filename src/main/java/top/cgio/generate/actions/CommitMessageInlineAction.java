package top.cgio.generate.actions;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.util.IconLoader;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.vcs.CommitMessageI;
import com.intellij.openapi.vcs.VcsDataKeys;
import org.jetbrains.annotations.NotNull;
import top.cgio.generate.services.AIService;
import top.cgio.generate.services.AIServiceFactory;
import top.cgio.generate.services.GitService;

import javax.swing.*;
import java.awt.*;

/**
 * 在Git提交信息输入框上方添加AI生成按钮
 * 类似通义灵码的实现方式
 */
public class CommitMessageInlineAction extends AnAction {
    private static final Logger LOG = Logger.getInstance(CommitMessageInlineAction.class);

    public CommitMessageInlineAction() {
        super("AI生成提交信息", "使用AI智能生成提交信息", AllIcons.Actions.IntentionBulb);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        if (project == null) {
            return;
        }

        try {
            GitService gitService = new GitService(project);

            // 检查是否是Git项目
            if (!gitService.isGitProject()) {
                return;
            }

            // 检查是否有未提交的变更
            if (!gitService.hasUncommittedChanges()) {
                return;
            }

            // 生成提交信息并直接填充到输入框
            generateAndFillCommitMessage(project, e);

        } catch (Exception ex) {
            LOG.error("生成提交信息失败", ex);
            // 静默处理错误，不显示对话框
        }
    }

    /**
     * 生成提交信息并直接填充到输入框
     */
    private void generateAndFillCommitMessage(@NotNull Project project, @NotNull AnActionEvent e) {
        // 创建进度指示器
        ProgressIndicator progressIndicator = new ProgressIndicator();

        // 在后台线程中生成提交信息
        SwingWorker<String, Void> worker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                try {
                    GitService gitService = new GitService(project);
                    var changes = gitService.getUncommittedChanges();
                    String changesDescription = gitService.getChangesDescription(changes);

                    AIService aiService = AIServiceFactory.createAIService(project);
                    return aiService.generateCommitMessage(changesDescription, "conventional");
                } catch (Exception ex) {
                    LOG.error("生成提交信息时发生异常", ex);
                    throw ex;
                }
            }

            @Override
            protected void done() {
                // 确保进度条在处理完成后才关闭
                SwingUtilities.invokeLater(() -> {
                    try {
                        String result = get();
                        if (result != null && !result.startsWith("错误")) {
                            // 在EDT线程中填充到commit输入框，无提示
                            boolean success = fillCommitMessage(result, e);

                            if (!success) {
                                // 如果填充失败，复制到剪贴板作为备选方案，无提示
                                java.awt.Toolkit.getDefaultToolkit()
                                    .getSystemClipboard()
                                    .setContents(new java.awt.datatransfer.StringSelection(result), null);
                            }
                        } else {
                            LOG.warn("生成提交信息失败: " + result);
                        }
                    } catch (Exception ex) {
                        LOG.error("处理生成结果失败", ex);
                        // 静默处理错误，不显示对话框
                    } finally {
                        // 最后关闭进度条
                        progressIndicator.dispose();
                    }
                });
            }
        };

        // 添加异常处理，确保进度条能正确关闭
        worker.addPropertyChangeListener(evt -> {
            if ("state".equals(evt.getPropertyName()) && SwingWorker.StateValue.DONE.equals(evt.getNewValue())) {
                try {
                    worker.get();
                } catch (Exception ex) {
                    LOG.error("后台任务执行失败", ex);
                    SwingUtilities.invokeLater(() -> {
                        progressIndicator.dispose();
                    });
                }
            }
        });

        // 显示进度指示器
        progressIndicator.show();
        worker.execute();
    }

    /**
     * 填充提交信息到commit输入框，无提示
     */
    private boolean fillCommitMessage(String commitMessage, AnActionEvent e) {
        Project project = e.getRequiredData(CommonDataKeys.PROJECT);
        try {
            CommitMessageI commitPanel = e.getData(VcsDataKeys.COMMIT_MESSAGE_CONTROL);
            if(commitPanel != null){
                commitPanel.setCommitMessage(commitMessage);
                LOG.warn("已填充提交信息");
                return true;
            }
            return false;
        } catch (Exception ex) {
            LOG.error("填充提交信息时发生异常", ex);
            Messages.showErrorDialog(project,
                    "Error: " + ex.getMessage(),
                    "Generate Commit Message Error");
            return false;
        }
    }


    @Override
    public void update(@NotNull AnActionEvent e) {
        Project project = e.getProject();
        boolean enabled = false;

        if (project != null) {
            try {
                GitService gitService = new GitService(project);
                enabled = gitService.isGitProject() && gitService.hasUncommittedChanges();
            } catch (Exception ex) {
                LOG.debug("检查Git状态失败", ex);
            }
        }

        e.getPresentation().setEnabled(enabled);
        e.getPresentation().setVisible(enabled);
    }

    /**
     * 简单的进度指示器
     */
    private static class ProgressIndicator {
        private JDialog dialog;
        private JProgressBar progressBar;
        private JLabel label;
        private volatile boolean disposed = false;

        public ProgressIndicator() {
            // 确保在EDT线程中创建UI组件
            if (!SwingUtilities.isEventDispatchThread()) {
                try {
                    SwingUtilities.invokeAndWait(() -> initializeDialog());
                } catch (Exception e) {
                    LOG.error("初始化进度对话框失败", e);
                }
            } else {
                initializeDialog();
            }
        }

        private void initializeDialog() {
            dialog = new JDialog();
            dialog.setTitle("AI生成中");
            dialog.setSize(300, 100);
            dialog.setLocationRelativeTo(null);
            dialog.setModal(false);
            dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            dialog.setAlwaysOnTop(true);
            dialog.setResizable(false);

            JPanel panel = new JPanel();
            panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            panel.setLayout(new BorderLayout(10, 10));

            label = new JLabel("正在生成AI提交信息...", SwingConstants.CENTER);
            label.setFont(label.getFont().deriveFont(Font.PLAIN, 12));

            progressBar = new JProgressBar();
            progressBar.setIndeterminate(true);
            progressBar.setPreferredSize(new Dimension(250, 20));

            panel.add(label, BorderLayout.NORTH);
            panel.add(progressBar, BorderLayout.CENTER);

            dialog.add(panel);
        }

        public void show() {
            if (!disposed && dialog != null) {
                SwingUtilities.invokeLater(() -> {
                    if (!disposed && dialog != null) {
                        dialog.setVisible(true);
                        dialog.toFront();
                    }
                });
            }
        }

        public void dispose() {
            if (!disposed) {
                disposed = true;
                SwingUtilities.invokeLater(() -> {
                    if (dialog != null) {
                        try {
                            dialog.setVisible(false);
                            dialog.dispose();
                        } catch (Exception e) {
                            LOG.error("关闭进度对话框失败", e);
                        }
                    }
                });
            }
        }
    }
}