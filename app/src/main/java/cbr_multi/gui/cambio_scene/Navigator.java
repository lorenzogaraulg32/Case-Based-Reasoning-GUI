package cbr_multi.gui.cambio_scene;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.MainLayoutController;
import cbr_multi.gui.appState.AppState;
import cbr_multi.gui.appState.ConfigManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;


/**
 * Classe che si occupa della navigazione fra diverse scene e di gestire lo stage
 */
public class Navigator {

    //orchestratore
    private final AppState appState;

    private final Stage stage;
    private MainLayoutController mainLayoutController;


    // Cache delle view
    private final Map<String, CachedView> cache = new HashMap<>();

    final int WIDTH = 1250;
    final int HEIGHT = 900;


    public Navigator(Stage stage) {
        this.stage = stage;
        stage.setOnCloseRequest(event -> {
            cleanupConfigFilesOnExit();
        });
        this.appState = new AppState();
    }

    /**
    * Elimina il file di lavoro temporaneo all'uscita dal programma
     */
    private void cleanupConfigFilesOnExit() {
        try {
            ConfigManager configManager = appState.getConfigManager();
            File working = configManager.getWorkingFileConfig();
            if (working != null && working.exists()) {
                Files.deleteIfExists(working.toPath());
                configManager.setWorkingFileConfig(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Gestisce il salvataggio delle scene in memoria, per caricarle una sola volta e mantenere la configurazione attiva al cambio.
     */
    public static class CachedView {
        final Node view;
        final ControllerGUI controller;

        CachedView(Node view, ControllerGUI controller) {
            this.view = view;
            this.controller = controller;
        }

        public ControllerGUI getController() {
            return controller;
        }
    }

    public void init() {
        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/main-layout.fxml")
            );

            Scene scene = new Scene(loader.load());
            mainLayoutController = loader.getController();
            mainLayoutController.setNav(this);
            mainLayoutController.setAppState(this.appState);

            stage.setScene(scene);
            stage.setMinHeight(HEIGHT);
            stage.setMinWidth(WIDTH);
            stage.show();

            mainLayoutController.getMenuController().onFilesBTNClicked();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Se la scena è già stata caricata la recupera, se no la carica
     */
    private void show(String fxmlPath) {
        try {

            CachedView cached = cache.get(fxmlPath);
            if (cached == null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));

                Node node = loader.load();
                ControllerGUI controller = loader.getController();
                controller.setNav(this);
                controller.setAppState(this.appState);

                cached = new CachedView(node, controller);
                cache.put(fxmlPath, cached);
            }

            mainLayoutController.setContent(cached.view);
            cached.getController().init();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void infoAlert(String title, String header, String body) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(body);
        alert.getButtonTypes().setAll(ButtonType.OK);
        alert.getDialogPane().lookupButton(ButtonType.OK).requestFocus();
        alert.showAndWait();
    }


    public void showFiles() {
        show("/ui/files-upload/files-upload.fxml");
    }

    public void showMetadataSettings() {
        show("/ui/metadata-settings/metadata-settings.fxml");
    }

    public void showFeaturesRoles() {
        show("/ui/features-roles/features-role.fxml");
    }

    public void showExperiment() {
        show("/ui/experiment/experiment.fxml");
    }

    public void showValidation() {
        show("/ui/validation/validation.fxml");
    }

    public Stage getStage() {
        return stage;
    }

    public Map<String, CachedView> getCache() {
        return cache;
    }
}
