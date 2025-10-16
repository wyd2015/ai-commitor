package top.cgio.generate.services;

import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vcs.changes.Change;
import com.intellij.openapi.vcs.changes.ChangeListManager;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Git服务类，负责处理Git相关的操作
 */
public class GitService {
    private static final Logger LOG = Logger.getInstance(GitService.class);

    private final Project project;

    public GitService(@NotNull Project project) {
        this.project = project;
    }

    /**
     * 检查项目是否是Git仓库（简化版本）
     */
    public boolean isGitProject() {
        try {
            ChangeListManager changeListManager = ChangeListManager.getInstance(project);
            return changeListManager != null;
        } catch (Exception e) {
            LOG.debug("检查Git仓库失败", e);
            return false;
        }
    }

    /**
     * 获取所有未提交的变更
     */
    @NotNull
    public List<Change> getUncommittedChanges() {
        ChangeListManager changeListManager = ChangeListManager.getInstance(project);
        return new ArrayList<>(changeListManager.getAllChanges());
    }

    /**
     * 获取变更的详细描述
     */
    @NotNull
    public String getChangesDescription(@NotNull List<Change> changes) {
        if (changes.isEmpty()) {
            return "没有检测到任何变更。";
        }

        StringBuilder description = new StringBuilder();
        description.append("检测到以下文件变更：\n\n");

        Map<String, List<Change>> changesByType = groupChangesByType(changes);

        for (Map.Entry<String, List<Change>> entry : changesByType.entrySet()) {
            String changeType = entry.getKey();
            List<Change> changesOfType = entry.getValue();

            description.append("【").append(changeType).append("】\n");
            for (Change change : changesOfType) {
                String filePath = getChangeFilePath(change);
                String details = getChangeDetails(change);
                description.append("- ").append(filePath);
                if (!details.isEmpty()) {
                    description.append(": ").append(details);
                }
                description.append("\n");
            }
            description.append("\n");
        }

        return description.toString();
    }

    /**
     * 按变更类型分组变更
     */
    private Map<String, List<Change>> groupChangesByType(@NotNull List<Change> changes) {
        Map<String, List<Change>> groupedChanges = new LinkedHashMap<>();

        for (Change change : changes) {
            String changeType = getChangeType(change);
            groupedChanges.computeIfAbsent(changeType, k -> new ArrayList<>()).add(change);
        }

        return groupedChanges;
    }

    /**
     * 获取变更类型
     */
    private String getChangeType(@NotNull Change change) {
        if (change.getBeforeRevision() == null && change.getAfterRevision() != null) {
            return "新增文件";
        } else if (change.getBeforeRevision() != null && change.getAfterRevision() == null) {
            return "删除文件";
        } else if (change.getBeforeRevision() != null && change.getAfterRevision() != null) {
            return "修改文件";
        } else {
            return "未知变更";
        }
    }

    /**
     * 获取变更文件路径
     */
    private String getChangeFilePath(@NotNull Change change) {
        try {
            if (change.getAfterRevision() != null) {
                return change.getAfterRevision().getFile().getPath();
            } else if (change.getBeforeRevision() != null) {
                return change.getBeforeRevision().getFile().getPath();
            }
            return "未知文件";
        } catch (Exception e) {
            LOG.debug("获取文件路径失败", e);
            return "未知文件";
        }
    }

    /**
     * 获取变更详情
     */
    private String getChangeDetails(@NotNull Change change) {
        boolean isNew = change.getBeforeRevision() == null && change.getAfterRevision() != null;
        boolean isDeleted = change.getBeforeRevision() != null && change.getAfterRevision() == null;

        if (isNew) {
            return "新建";
        } else if (isDeleted) {
            return "删除";
        } else if (change.getBeforeRevision() != null && change.getAfterRevision() != null) {
            return "内容已修改";
        }
        return "";
    }

    /**
     * 获取变更的diff信息
     */
    @NotNull
    public String getChangesDiff(@NotNull List<Change> changes) {
        StringBuilder diffBuilder = new StringBuilder();

        for (Change change : changes) {
            try {
                String filePath = getChangeFilePath(change);
                diffBuilder.append("文件: ").append(filePath).append("\n");

                if (change.getBeforeRevision() != null && change.getAfterRevision() != null) {
                    // 对于修改的文件，获取简要的变更说明
                    diffBuilder.append("类型: 修改\n");
                } else if (change.getBeforeRevision() == null && change.getAfterRevision() != null) {
                    diffBuilder.append("类型: 新增\n");
                } else if (change.getBeforeRevision() != null && change.getAfterRevision() == null) {
                    diffBuilder.append("类型: 删除\n");
                }

                diffBuilder.append("---\n");

            } catch (Exception e) {
                LOG.warn("获取变更diff信息时出错: " + e.getMessage());
            }
        }

        return diffBuilder.toString();
    }

    /**
     * 检查是否有未提交的变更
     */
    public boolean hasUncommittedChanges() {
        ChangeListManager changeListManager = ChangeListManager.getInstance(project);
        return !changeListManager.getAllChanges().isEmpty();
    }
}