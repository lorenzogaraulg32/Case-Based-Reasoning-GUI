package cbr_multi.gui.cambio_scene;

import cbr_multi.gui.ControllerGUI;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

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
    public Label header;
    public Button experiment_res_btn;

    @Override
    public void init() {
        experiment_res_btn.setDisable(true);
    }

    @Override
    public void refresh() {

    }

    public void onFilesBTNClicked() {
        getNav().showFiles();
        setActive(files_upload_btn, "Caricamento dei files");
    }

    public void onMetadataSettingsClicked() {
        getNav().showMetadataSettings();
        setActive(metadata_settings_button, "Impostazione dei metadati");
    }

    public void onFeaturesRolesClicked() {
        getNav().showFeaturesRoles();
        setActive(features_roles_btn, "Definizione dei ruoli");
    }

    public void onExperimentClicked() {
        getNav().showExperiment();
        setActive(experiment_btn, "Esperimento");

    }

    public void onValidationClicked() {
        getNav().showValidation();
        setActive(validation_btn, "Validazione");

    }

    public void onResultClicked() {
        getNav().showExperimentResults();
        setActive(experiment_res_btn, "Risultati Esperimento");
    }

    /* !!!!!! EVENTUALI NUOVI BOTTONI VANNO AGGIUNTI ALL'ARRAY!!!!! */
    private void setActive(Button activeButton, String headerText) {
        Button[] buttons = {
                files_upload_btn,
                metadata_settings_button,
                features_roles_btn,
                experiment_btn,
                validation_btn,
                experiment_res_btn
        };

        for (Button button : buttons) {
            button.getStyleClass().remove("active");
        }

        if (!activeButton.getStyleClass().contains("active")) {
            activeButton.getStyleClass().add("active");
        }

        header.setText(headerText);
    }


    public void enableExperimentResultBtn() {
        experiment_res_btn.setDisable(false);
    }
}
