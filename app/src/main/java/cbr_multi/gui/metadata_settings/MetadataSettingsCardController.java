package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.appState.ConfigManager;
import cbr_multi.gui.cambio_scene.Navigator;
import cbrlib.metadata.MetadataProprieta;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.List;

import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.*;

//TODO: REFRACTORING PESANTE SUI DUE METODI CHILOMETRICI


public class MetadataSettingsCardController extends ControllerGUI {

    @Override
    public void init() {

    }

    //enum per lo stato di un metadata proprietà
    public enum metadataStatus {
        MISSING, AUTO_GENERATED, MOD_REQ
    }


    //reference al config managfer
    private ConfigManager configManager;

    //dati necessari
    private MetadataProprieta metadataProprieta;
    private Node card;
    private ArrayList<metadataStatus> status;
    private String oldRange = null;
    private Navigator navigator;

    //campi grafici
    public Label nome_label;
    public Button autoIcon;
    public Button missingCsvIcon;
    public ChoiceBox<String> tipo_box;
    public CheckBox opzionale_box;
    public HBox range_hBox;
    public Label range_label;
    public Button edit_range_btn;
    public CheckBox strong_range_box;
    public ChoiceBox<String> dist_func_box;
    public Label stato_label;


    /*---------------------------------/
                  SET UP
   /---------------------------------*/

    /**
     * Impostazione iniziale della card
     *
     * @param metadataProprieta metadato da visualizzare
     * @param card              nodo grafico della card
     * @param status            stato iniziale del metadato (vedi enum {@link metadataStatus})
     */
    public void setFields(MetadataProprieta metadataProprieta, Node card, ArrayList<metadataStatus> status, ConfigManager configManager) {
        this.card = card;
        this.status = status;
        this.metadataProprieta = metadataProprieta;
        this.configManager = configManager;
        this.nome_label.setText(metadataProprieta.nome);
        this.tipo_box.getItems().setAll(configManager.getTipiConsentiti().keySet());
        tipo_box.getSelectionModel().select(metadataProprieta.tipo);
        initStrongRange();
        initOpzionale();
        initRange();
        refreshDistanceChoicesForType(metadataProprieta.tipo);
        listenersSetUp();
        statusVisualizer();
    }

    private void initStrongRange() {
        if (metadataProprieta.strongRange) {
            this.strong_range_box.setSelected(true);
        } else {
            this.strong_range_box.setSelected(false);
        }
    }

    private void initOpzionale() {
        if (metadataProprieta.opzionale) {
            this.opzionale_box.setSelected(true);
        } else {
            this.opzionale_box.setSelected(false);
        }
    }

    private void initRange() {
        FontIcon pencil = new FontIcon("fas-pencil-alt");
        pencil.setIconSize(14);
        edit_range_btn.setGraphic(pencil);
        if (metadataProprieta.range == null || metadataProprieta.range.isBlank()) {
            this.range_label.setText("unset");
            range_label.setTooltip(null);
            status.add(MOD_REQ);
        } else {
            this.range_label.setText(metadataProprieta.range);
            range_label.setTooltip(new Tooltip(metadataProprieta.range));
        }
    }




    /*---------------------------------/
               EDITING RANGE
   /---------------------------------*/

    /**
     * Orchestratore per la modifica del range
     */
    public void editRange() {
        String oldValue = metadataProprieta.range == null ? "" : metadataProprieta.range;
        Dialog<String> dialog = rangeDialogInit();

        ButtonType saveBtn = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancBtn = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        dialog.getDialogPane().getButtonTypes().setAll(saveBtn, cancBtn);

        TextArea oldValueArea = rangeOldValueArea(oldValue);

        Label errorLabel = rangeErrLabel();

        TextField newField = new TextField(oldValue);
        newField.setPromptText("Valori separati da ';' (es: a;b;c)");

        VBox layout = rangeLayoutBuilder(oldValueArea, newField, errorLabel);
        dialog.getDialogPane().setContent(layout);

        Node saveNode = dialog.getDialogPane().lookupButton(saveBtn);

        rangeValidation(newField, errorLabel, saveNode);

        dialog.setResultConverter(button -> {
            if (button.equals(saveBtn)) {
                return newField.getText().trim();
            }
            return null;
        });

        //aggiorno variabili al click
        dialog.showAndWait().ifPresent(newValue -> {
            rangeApplyMod(newValue.toString());
            configManager.setModified(true);
            tryToUpdateMetadataView();
        });
    }

    private Dialog<String> rangeDialogInit() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Modifica range");
        dialog.setHeaderText("Aggiorna il range del metadato");
        return dialog;
    }

    private TextArea rangeOldValueArea(String oldValue) {
        TextArea oldValueArea;
        if (metadataProprieta.range == null || metadataProprieta.range.isBlank()) {
            if (oldRange == null) {
                oldValueArea = new TextArea("unset");
            } else {
                oldValueArea = new TextArea(oldRange);
            }
        } else {
            oldValueArea = new TextArea(oldValue);
        }
        oldValueArea.setEditable(false);
        oldValueArea.setWrapText(true);
        oldValueArea.setPrefRowCount(3);
        return oldValueArea;
    }

    private Label rangeErrLabel() {
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        return errorLabel;
    }

    private void rangeValidation(TextField newField, Label errorLabel, Node saveNode) {
        //validazione live (non chiude il dialog)
        Runnable validate = () -> {
            String err = configManager.isRangeCompatible(metadataProprieta.tipo, newField.getText());
            if (err == null || err.isEmpty()) {
                saveNode.setDisable(false);
                errorLabel.setVisible(false);
                errorLabel.setText("");
            } else {
                saveNode.setDisable(true);
                errorLabel.setVisible(true);
                errorLabel.setText(err);
            }
        };

        validate.run();
        newField.textProperty().addListener((obs, oldV, newV) -> validate.run());

    }

    private VBox rangeLayoutBuilder(TextArea oldValueArea, TextField newField, Label errorLabel) {
        Label oldLabel = new Label("Valore precedente:");
        Label newLabel = new Label("Nuovo valore:");

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(10));
        layout.getChildren().addAll(
                oldLabel,
                oldValueArea,
                newLabel,
                newField,
                errorLabel
        );
        return layout;
    }

    private void rangeApplyMod(String newValue) {
        metadataProprieta.range = newValue;
        range_label.setText(newValue);
        range_label.setTooltip(new Tooltip(newValue));
        status.remove(MOD_REQ);
        oldRange = null;
        statusVisualizer();
    }




    /*---------------------------------/
                LISTENERS
   /---------------------------------*/

    /**
     * Gestisce i listenere dei vari choiceBox e selectionBox
     */
    private void listenersSetUp() {
        //il tipo selezionabile d
        tipo_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            onTypeChanged(newValue);
            configManager.setModified(true);
            tryToUpdateMetadataView();
        });
        dist_func_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;
            metadataProprieta.funzionedistanza = newValue.toString();
            configManager.setModified(true);
            tryToUpdateMetadataView();
        });
        opzionale_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.opzionale = newValue;
            configManager.setModified(true);
            tryToUpdateMetadataView();
        });

        strong_range_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.strongRange = newValue;
            configManager.setModified(true);
            tryToUpdateMetadataView();
        });
    }

    /**
     * Modifica i parametri range e funzione di distanza al cambio del tipo
     *
     * @param newValue Nuovo tipo selezionato
     */
    private void onTypeChanged(String newValue) {
        if (newValue == null) return;
        metadataProprieta.tipo = newValue.toString();
        refreshDistanceChoicesForType(metadataProprieta.tipo);
        String err = configManager.isRangeCompatible(metadataProprieta.tipo, metadataProprieta.range);
        if (err != null) {
            saveOldRange();
            metadataProprieta.range = null;
            range_label.setText("unset");
            range_label.setTooltip(null);
            if (!status.contains(MOD_REQ)) status.add(MOD_REQ);
        } else {
            if (status.contains(MOD_REQ)) status.remove(MOD_REQ);
        }
        statusVisualizer();
    }


    /*---------------------------------/
             GESTIONE ICONE
    /---------------------------------*/
    private void resetIcons() {
        autoIcon.setVisible(false);
        autoIcon.setManaged(false);
        autoIcon.setGraphic(null);
        autoIcon.setTooltip(null);

        missingCsvIcon.setVisible(false);
        missingCsvIcon.setManaged(false);
        missingCsvIcon.setGraphic(null);
        missingCsvIcon.setTooltip(null);
    }

    private void showAutoIcon() {
        autoIcon.setVisible(true);
        autoIcon.setManaged(true);
        FontIcon ico = new FontIcon("fas-plus-circle");
        ico.setIconSize(14);
        autoIcon.setGraphic(ico);
        autoIcon.setTooltip(new Tooltip("Aggiunto automaticamente dal CSV (mancava nel config)."));
    }

    private void showMissingCsvIcon() {
        missingCsvIcon.setVisible(true);
        missingCsvIcon.setManaged(true);
        FontIcon ico = new FontIcon("fas-exclamation-triangle");
        ico.setIconSize(14);
        missingCsvIcon.setGraphic(ico);
        missingCsvIcon.setTooltip(new Tooltip("Non presente nel CSV: verra' ignorato."));
    }





    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    private void saveOldRange() {
        if (!(metadataProprieta.range == null || metadataProprieta.range.isBlank())) {
            oldRange = metadataProprieta.range;
        }
    }

    /**
     * Si occupa di aggiornare il choice box della funzione di distanza in base al tipo selezionato
     * NOTA: Il contrario non accade mai!
     */
    private void refreshDistanceChoicesForType(String tipo) {
        //filtro la mappa tramite il metodo che verifica la compatibilità
        List<String> allowed = configManager.getDistanceConsentiti().keySet().stream().filter(df -> configManager.isDistanceCompatible(tipo, df)).toList();

        dist_func_box.getItems().setAll(allowed);
        dist_func_box.getItems().add(0, "default"); // default sempre disponibile

        // se la distanza corrente non è più valida -> default
        String current = metadataProprieta.funzionedistanza;
        if (current == null || !dist_func_box.getItems().contains(current)) {
            dist_func_box.getSelectionModel().select("default");
            metadataProprieta.funzionedistanza = "default";
        } else {
            dist_func_box.getSelectionModel().select(current);
        }
    }

    public void statusVisualizer() {
        resetIcons();
        if (!card.getStyleClass().contains("meta")) card.getStyleClass().add("meta");
        card.getStyleClass().removeAll("ok", "mod-req");
        if (status.contains(MISSING)) showMissingCsvIcon();
        if (status.contains(AUTO_GENERATED)) showAutoIcon();
        if (status.contains(MOD_REQ)) {
            card.getStyleClass().add("mod-req");
            stato_label.setText("Controllare la validita' del range!");
            stato_label.setTooltip(new Tooltip("Controllare la validita' del range!"));
        } else {
            card.getStyleClass().add("ok");
            stato_label.setText("Valido");
        }
    }

    private void tryToUpdateMetadataView() {
        Navigator.CachedView cachedView = getNav().getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.init();
        }
    }

    /*---------------------------------/
             Getter e setter
    /---------------------------------*/
    public MetadataProprieta getMetadataProprieta() {
        return metadataProprieta;
    }

    public ArrayList<metadataStatus> getStatus() {
        return status;
    }

    public void setStatus(ArrayList<metadataStatus> status) {
        this.status = status;
    }
}
