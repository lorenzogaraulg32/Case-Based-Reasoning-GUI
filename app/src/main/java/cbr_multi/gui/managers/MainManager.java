package cbr_multi.gui.managers;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.utility.ControllerBridge;
import cbr_multi.gui.validation.ValidationManager;

import java.io.IOException;

/**
 * Manager principale che funziona da orchestratore per i vari manager
 */
public class MainManager implements ControllerBridge {

    private final FileManager fileManager;
    private final ConfigManager configManager;
    private final ExperimentManager experimentManager;
    private final ValidationManager validationManager;
    private final Navigator navigator;

    public MainManager(Navigator navigator) {

        this.navigator = navigator;
        this.fileManager = new FileManager();
        this.configManager = new ConfigManager();
        this.experimentManager = new ExperimentManager();
        this.validationManager = new ValidationManager();
    }


    public void resetConfiguration() throws IOException {
        fileManager.setUploadedFileConfig(null);
        fileManager.deleteWorkingFile();
        fileManager.setDefaultGenerated(false);
        configManager.setDataPackEnabled(false);
        configManager.setPackData(null);
        resetModified(navigator);
    }

    public FileManager getFileManager() {
        return fileManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public ExperimentManager getExperimentManager() {
        return experimentManager;
    }

    public ValidationManager getValidationManager() {
        return validationManager;
    }

    public Navigator getNavigator() {
        return navigator;
    }
}
