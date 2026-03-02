package cbr_multi.gui.appState;

import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoaderJson;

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
