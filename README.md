# AI Commitor

一个基于DeepSeek模型为IntelliJ IDEA生成详细、结构化Git提交信息的智能插件，提供类似通义灵码的用户体验。

## 🚀 功能特性

- 🤖 **智能生成**: 基于DeepSeek模型分析代码变更，生成详细、结构化的提交信息
- 📝 **详细分析**: 深入分析代码变更的技术细节、业务逻辑和实现思路
- 🎯 **通义灵码体验**: 在Git提交对话框中直接生成，无打扰填充到输入框
- 🔧 **易于配置**: 简洁的设置界面，支持API密钥安全管理
- ⚡ **静默操作**: 生成后直接填充，无需手动复制粘贴
- 🎨 **多种格式**: 支持Conventional Commits、Simple等提交信息格式
- 🌐 **网络诊断**: 内置网络连接诊断工具，快速解决连接问题

## 📋 系统要求

### 支持的IDE版本
- IntelliJ IDEA 2024.3.3 及以上版本
- IntelliJ IDEA Community Edition 2024.3.3 及以上版本
- Android Studio 2024.3.3 及以上版本
- 其他基于IntelliJ Platform的IDE

### 环境要求
- JDK 17+
- Git 2.0+
- 网络连接（访问DeepSeek API）

## 📦 安装方法

### 方法一：从插件市场安装（推荐）
1. 打开 IntelliJ IDEA
2. 进入 `File` -> `Settings` -> `Plugins`
3. 搜索 "AI Commitor"
4. 点击 `Install` 安装并重启IDE

### 方法二：手动安装
1. 从 [Releases](https://github.com/wcg/ai-commit-plugin/releases) 下载最新插件包
2. 打开 IntelliJ IDEA
3. 进入 `File` -> `Settings` -> `Plugins`
4. 点击设置图标 ⚙️，选择 `Install Plugin from Disk...`
5. 选择下载的插件包文件并安装

## ⚙️ 配置方法

### 1. 获取DeepSeek API密钥
1. 访问 [DeepSeek平台](https://platform.deepseek.com/)
2. 注册账号并登录
3. 进入API密钥页面创建新密钥
4. 复制API密钥（格式：sk-...）

### 2. 配置插件
1. 打开 IDEA，进入 `File` -> `Settings` -> `Tools` -> `AI Commit Generator`
2. 输入您的DeepSeek API密钥
3. 点击"测试连接"验证配置
4. 根据需要调整其他设置：
   - **默认格式**: 选择提交信息格式
   - **最大Token数**: 控制生成内容长度（默认：500）
   - **Temperature**: 控制生成内容的随机性（0.0-1.0，默认：0.7）

## 🎯 使用方法

### 基本使用流程
1. **进行代码变更**: 修改、添加或删除文件
2. **打开Git提交对话框**: `Ctrl+K` (Windows/Linux) 或 `Cmd+K` (Mac)
3. **点击AI生成**: 在提交信息输入框上方点击"AI生成"按钮
4. **查看结果**: AI会自动分析变更并直接填充详细的提交信息
5. **微调提交**: 可根据需要手动调整生成的提交信息

### 生成效果示例

#### Conventional Commits格式
```
feat(auth): 添加用户JWT认证系统

- 实现基于JWT的用户认证机制
- 添加登录表单验证和错误处理
- 集成Redis存储用户会话信息
- 更新用户权限验证中间件
- 添加API访问令牌刷新功能
```

#### Simple格式
```
重构代码结构并优化性能

主要变更：
- 将服务层代码重构为模块化架构
- 优化数据库查询性能，减少N+1问题
- 引入缓存机制提升响应速度
- 统一异常处理和日志记录
- 更新单元测试覆盖新的代码结构
```

## 🔧 配置选项详解

### API设置
- **DeepSeek API密钥**: 必填，用于访问DeepSeek模型
- **最大Token数**: 生成内容的最大长度（1-1000，默认：500）
- **Temperature**: 控制生成内容的创造性和随机性（0.0-1.0，默认：0.7）

### 格式设置
- **默认格式**:
  - `conventional`: Conventional Commits格式（推荐）
  - `simple`: 简单详细描述格式

### 用户体验
- **自动复制**: 当直接填充失败时，自动复制到剪贴板
- **显示变更对话框**: 生成前显示详细的文件变更信息

## 🛠️ 故障排除

### 常见问题

**Q: 插件按钮没有显示在Git提交对话框中**
A: 检查以下项目：
- 确保项目已初始化为Git仓库
- 确保有未提交的文件变更
- 尝试重启IDEA

**Q: API连接测试失败**
A: 可能的解决方案：
- 检查DeepSeek API密钥是否正确
- 确认网络连接正常
- 使用"网络诊断"工具检查连接状态
- 检查API密钥是否有效且未过期

**Q: 生成的提交信息不够详细**
A: 尝试以下调整：
- 增加"最大Token数"到800-1000
- 确保"Temperature"设置在0.6-0.8之间
- 检查是否有足够的代码变更内容供AI分析

**Q: 插件在Community Edition中不工作**
A: 本插件完全支持IntelliJ IDEA Community Edition 2024.3.3+版本

### 网络问题诊断
使用内置的网络诊断工具：
1. 进入设置页面，点击"网络诊断"按钮
2. 查看诊断结果：
   - ✅ 网络连接正常：检查API密钥配置
   - ⚠️ 部分连接失败：可能存在防火墙或代理问题
   - ❌ 连接失败：检查网络设置和DNS配置

### 日志查看
插件日志位置：
- **Windows**: `Help` -> `Show Log in Explorer`
- **macOS**: `Help` -> `Show Log in Finder`
- **Linux**: `Help` -> `Show Log in Files`

搜索关键词：`AI Commitor`、`DeepSeek`、`CommitMessage`

## 💡 使用技巧

### 提高生成质量
1. **清晰的代码变更**: 确保代码变更逻辑清晰，相关修改集中提交
2. **合理的变更粒度**: 避免一次提交过多无关的变更
3. **有意义的文件名**: 使用描述性的文件名和变量名
4. **适当的注释**: 在关键代码处添加注释说明

### 最佳实践
1. **定期检查API密钥**: 确保API密钥有效且有足够配额
2. **合理设置Token数**: 根据项目复杂度调整最大Token数
3. **及时更新插件**: 保持插件为最新版本以获得最佳体验
4. **备份重要配置**: 定期备份插件设置

## 🏗️ 开发信息

### 技术栈
- **语言**: Java 17+
- **框架**: IntelliJ Platform SDK
- **构建工具**: Gradle 8.0+
- **AI模型**: DeepSeek API
- **网络库**: OkHttp

### 开发环境要求
- IntelliJ IDEA 2024.3.3+
- JDK 17+
- Gradle 8.0+

### 构建步骤
```bash
# 克隆项目
git clone https://github.com/wyd2015/ai-commit-plugin.git
cd ai-commit-plugin

# 构建插件
./gradlew buildPlugin

# 运行测试
./gradlew test

# 在开发IDE中运行
./gradlew runIde

# 构建发布包
./gradlew build
```

### 项目结构
```
src/
├── main/
│   ├── java/top/cgio/generate/
│   │   ├── actions/          # 插件动作
│   │   ├── services/         # 核心服务
│   │   ├── settings/         # 配置相关
│   │   ├── ui/              # 用户界面组件
│   │   └── utils/           # 工具类
│   └── resources/
│       └── META-INF/
│           └── plugin.xml    # 插件配置文件
└── test/                    # 测试代码
```

## 🤝 贡献指南

我们欢迎社区贡献！请遵循以下步骤：

1. **Fork 项目** 到您的GitHub账户
2. **创建功能分支**: `git checkout -b feature/amazing-feature`
3. **提交更改**: `git commit -m 'Add amazing feature'`
4. **推送分支**: `git push origin feature/amazing-feature`
5. **创建Pull Request**: 详细描述您的更改

### 代码规范
- 遵循Java代码规范
- 添加适当的注释和文档
- 确保所有测试通过
- 更新相关文档

### 问题反馈
- 使用GitHub Issues报告bug
- 提供详细的错误信息和复现步骤
- 包含系统环境信息（IDE版本、操作系统等）

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📊 更新日志

### v1.0.0 (2024-10-16)
- 🎉 首次发布
- ✨ 基于DeepSeek模型的智能提交信息生成
- ✨ 支持详细、结构化的提交信息分析
- ✨ 通义灵码风格的用户体验
- ✨ 静默填充功能，无打扰操作
- ✨ 内置网络诊断工具
- ✨ 支持Conventional Commits和Simple格式
- ✨ 完整的IntelliJ IDEA Community Edition支持

## 📞 联系方式

- **项目维护者**: 静海潜蛟
- **邮箱**: wyd790108961@gmail.com
- **项目主页**: https://github.com/wyd2015/ai-commit-plugin
- **问题反馈**: https://github.com/wyd2015/ai-commit-plugin/issues

## 🙏 致谢

- 感谢 [DeepSeek](https://www.deepseek.com/) 提供的强大AI模型
- 感谢 [JetBrains](https://www.jetbrains.com/) 提供的IntelliJ Platform SDK
- 感谢所有贡献者和用户的宝贵反馈

---

⭐ 如果这个插件对您有帮助，请给我们一个Star！