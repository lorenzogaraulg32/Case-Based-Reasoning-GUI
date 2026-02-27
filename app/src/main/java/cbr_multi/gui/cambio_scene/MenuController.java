package cbr_multi.gui.cambio_scene;

import cbr_multi.gui.ControllerGUI;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

/*
 * Controller per bottoni cambio scena
 */
public class MenuController extends ControllerGUI {

    @FXML
    public Button files_upload_btn;
    public Button metadata_settings_button;
    public Button features_roles_btn;
    public Button experiment_btn;
    public Button validation_btn;

    @Override
    public void init(){

    }

    public void onFilesBTNClicked() {
        getNav().showFiles();
        files_upload_btn.getStyleClass().add("active");
        metadata_settings_button.getStyleClass().remove("active");
        features_roles_btn.getStyleClass().remove("active");
        experiment_btn.getStyleClass().remove("active");
        validation_btn.getStyleClass().remove("active");
    }

    public void onMetadataSettingsClicked() {
        getNav().showMetadataSettings();
        files_upload_btn.getStyleClass().remove("active");
        metadata_settings_button.getStyleClass().add("active");
        features_roles_btn.getStyleClass().remove("active");
        experiment_btn.getStyleClass().remove("active");
        validation_btn.getStyleClass().remove("active");
    }

    public void onFeaturesRolesClicked() {
        getNav().showFeaturesRoles();
        files_upload_btn.getStyleClass().remove("active");
        metadata_settings_button.getStyleClass().remove("active");
        features_roles_btn.getStyleClass().add("active");
        experiment_btn.getStyleClass().remove("active");
        validation_btn.getStyleClass().remove("active");
    }

    public void onExperimentClicked() {
        getNav().showExperiment();
        files_upload_btn.getStyleClass().remove("active");
        metadata_settings_button.getStyleClass().remove("active");
        features_roles_btn.getStyleClass().remove("active");
        experiment_btn.getStyleClass().add("active");
        validation_btn.getStyleClass().remove("active");
    }

    public void onValidationClicked() {
        getNav().showValidation();
        files_upload_btn.getStyleClass().remove("active");
        metadata_settings_button.getStyleClass().remove("active");
        features_roles_btn.getStyleClass().remove("active");
        experiment_btn.getStyleClass().remove("active");
        validation_btn.getStyleClass().add("active");
    }
}
