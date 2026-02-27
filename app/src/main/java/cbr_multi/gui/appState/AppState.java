package cbr_multi.gui.appState;

public class AppState {

    private ConfigManager configManager;

    public AppState() {
        this.configManager = new ConfigManager();
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public void setConfigManager(ConfigManager configManager) {
        this.configManager = configManager;
    }
}
