package cbr_multi.gui.cambio_scene;

import cbr_multi.gui.ContainerLayoutController;
import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.Manager.ConfigManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


/**
 * Classe che si occupa della navigazione fra diverse scene e di gestire lo stage
 */
public class Navigator {

    //orchestratore
    private final ConfigManager configManager;


    private final Stage stage;
    private ContainerLayoutController containerLayoutController;


    // Cache delle view
    private final Map<String, CachedView> cache = new HashMap<>();

    final int WIDTH = 1250;
    final int HEIGHT = 900;


    public Navigator(Stage stage) {
        this.stage = stage;
        this.configManager = new ConfigManager(this);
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

    /**
     * Inizializza il layout principale
     */
    public void init() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ui/main-layout.fxml")
            );

            Scene scene = new Scene(loader.load());
            containerLayoutController = loader.getController();
            containerLayoutController.setNav(this);

            stage.setScene(scene);
            stage.setMinHeight(HEIGHT);
            stage.setMinWidth(WIDTH);
            stage.show();

            //inizializzo alcune scene principali per permettere di iniettare il config manager
            containerLayoutController.getMenuController().onMetadataSettingsClicked();
            containerLayoutController.getMenuController().onFeaturesRolesClicked();
            containerLayoutController.getMenuController().onFilesBTNClicked();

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
                controller.setConfigManager(configManager);
                cached = new CachedView(node, controller);
                cache.put(fxmlPath, cached);
            }

            containerLayoutController.setContent(cached.view);
            cached.getController().init();

        } catch (IOException e) {
            e.printStackTrace();
        }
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
