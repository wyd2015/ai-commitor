package top.cgio.generate.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 插件设置存储类
 */
@Service
@State(name = "AppSettings", storages = @Storage("AICommitPluginSettings.xml"))
public final class AppSettings implements PersistentStateComponent<AppSettings.State> {

    public static class State {
        public String apiKey = "";
        public String apiProvider = "deepseek"; // 默认使用DeepSeek
        public String defaultFormat = "conventional";
        public int maxTokens = 150;
        public double temperature = 0.7;

        // Ollama相关配置
        public String ollamaUrl = "http://localhost:11434/api/chat";
        public String ollamaModel = "llama3.1";
    }

    private State state = new State();

    public static AppSettings getInstance() {
        return ApplicationManager.getApplication().getService(AppSettings.class);
    }

    @Override
    public @Nullable State getState() {
        return state;
    }

    @Override
    public void loadState(@NotNull State state) {
        XmlSerializerUtil.copyBean(state, this.state);
    }

    public String getApiKey() {
        return state.apiKey;
    }

    public void setApiKey(String apiKey) {
        state.apiKey = apiKey;
    }

    public String getApiProvider() {
        return state.apiProvider;
    }

    public void setApiProvider(String apiProvider) {
        state.apiProvider = apiProvider;
    }

    public String getDefaultFormat() {
        return state.defaultFormat;
    }

    public void setDefaultFormat(String defaultFormat) {
        state.defaultFormat = defaultFormat;
    }

    public int getMaxTokens() {
        return state.maxTokens;
    }

    public void setMaxTokens(int maxTokens) {
        state.maxTokens = maxTokens;
    }

    public double getTemperature() {
        return state.temperature;
    }

    public void setTemperature(double temperature) {
        state.temperature = temperature;
    }

    // Ollama相关的getter和setter
    public String getOllamaUrl() {
        return state.ollamaUrl;
    }

    public void setOllamaUrl(String ollamaUrl) {
        state.ollamaUrl = ollamaUrl;
    }

    public String getOllamaModel() {
        return state.ollamaModel;
    }

    public void setOllamaModel(String ollamaModel) {
        state.ollamaModel = ollamaModel;
    }
}