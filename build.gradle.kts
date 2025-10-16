plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.9.10"
    id("org.jetbrains.intellij") version "1.17.2"
}

group = "top.cgio.generate"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
}

intellij {
    // 使用IntelliJ IDEA Community 2024.3.3
    version.set("2024.3.3")
    type.set("IC") // IC 表示 Community 版本

    plugins.set(listOf("Git4Idea"))
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }

    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        kotlinOptions.jvmTarget = "17"
    }

    patchPluginXml {
        sinceBuild.set("243.1")
        untilBuild.set("243.*")
    }

    // 配置runIde任务，适用于macOS
    runIde {
        // 设置IDEA的JVM参数，适应macOS环境
        jvmArgs(
            "-Xmx1g",                    // 减少最大内存
            "-Xms256m",                  // 减少初始内存
            "-XX:MaxMetaspaceSize=256m", // 减少元空间大小
            "-XX:+UseG1GC",             // 使用G1垃圾收集器
            "-XX:+UseStringDeduplication", // 字符串去重
            "-Djava.awt.headless=false", // 确保有图形界面
            "-Djdk.http.auth.tunneling.disabledSchemes=\"\"", // 解决代理问题
            "-Dfile.encoding=UTF-8",    // 设置文件编码
            // SSL/TLS 网络配置
            "-Dhttps.protocols=TLSv1.2,TLSv1.3", // 支持现代TLS协议
            "-Djdk.tls.client.protocols=TLSv1.2,TLSv1.3",
            "-Dcom.sun.net.ssl.checkRevocation=false", // 禁用证书吊销检查
            "-Dtrust_anchor_cert_path=", // 清空信任锚点路径
            "-Djdk.tls.disableAlgorithms=", // 启用所有算法
            "-Djava.security.egd=file:/dev/./urandom" // 改善随机数生成
        )

        // 设置系统属性
        systemProperty("idea.auto.reload.plugins", "false")
        systemProperty("idea.is.internal", "false")  // 设为false减少启动时间
        systemProperty("idea.max.intellisense.filesize", "2500")
        systemProperty("idea.process.timeout", "30000")

        // macOS特定配置
        systemProperty("apple.laf.useScreenMenuBar", "true")
        systemProperty("apple.awt.UIElement", "false")  // 改为false避免dock图标问题

        // 设置插件目录
        pluginsDir = file("build/idea-sandbox/plugins")

        // 设置IDEA配置目录
        systemProperty("idea.config.path", file("build/idea-sandbox/config").absolutePath)
        systemProperty("idea.system.path", file("build/idea-sandbox/system").absolutePath)
        systemProperty("idea.plugins.path", file("build/idea-sandbox/plugins").absolutePath)
    }

    // 配置构建插件任务
    buildSearchableOptions {
        enabled = false
    }

    signPlugin {
        certificateChain.set(System.getenv("CERTIFICATE_CHAIN"))
        privateKey.set(System.getenv("PRIVATE_KEY"))
        password.set(System.getenv("PRIVATE_KEY_PASSWORD"))
    }

    publishPlugin {
        token.set(System.getenv("PUBLISH_TOKEN"))
    }

    // 清理任务
    clean {
        delete("build", "out")
    }
}