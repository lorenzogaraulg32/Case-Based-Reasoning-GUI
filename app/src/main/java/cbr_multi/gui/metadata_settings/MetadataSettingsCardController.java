package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.appState.ConfigManager;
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

public class MetadataSettingsCardController {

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

    //campi grafici
    public Label nome_label;
    public Button autoIcon;
    public Button missingCsvIcon;
    public ChoiceBox<String> tipo_box;
    public CheckBox opzionale_box;
    public HBox range_hBox;
    public Label range_label;
    public Button edit_btn;
    public CheckBox strong_range_box;
    public ChoiceBox<String> dist_func_box;
    public Label stato_label;


    /**
     * Impostazione iniziale della card
     *
     * @param metadataProprieta metadato da visualizzare
     * @param card              nodo grafico della card
     * @param status            stato iniziale del metadato (vedi enum {@link metadataStatus})
     */
    public void setFields(MetadataProprieta metadataProprieta, Node card, ArrayList<metadataStatus> status, ConfigManager configManager) {
        //imposto variabili
        this.card = card;
        this.status = status;
        this.metadataProprieta = metadataProprieta;
        this.configManager = configManager;
        //nome
        this.nome_label.setText(metadataProprieta.nome);

        //tipo
        this.tipo_box.getItems().setAll(configManager.getTipiConsentiti().keySet());
        tipo_box.getSelectionModel().select(metadataProprieta.tipo);

        //opzionale
        if (metadataProprieta.opzionale) {
            this.opzionale_box.setSelected(true);
        } else {
            this.opzionale_box.setSelected(false);
        }

        //strongRange
        if (metadataProprieta.strongRange) {
            this.strong_range_box.setSelected(true);
        } else {
            this.strong_range_box.setSelected(false);
        }

        //range
        FontIcon pencil = new FontIcon("fas-pencil-alt");
        pencil.setIconSize(14);
        edit_btn.setGraphic(pencil);
        if (metadataProprieta.range == null || metadataProprieta.range.isBlank()) {
            //imposto valore di default per il range
            this.range_label.setText("unset");
            range_label.setTooltip(null);
            status.add(MOD_REQ);
        } else {
            this.range_label.setText(metadataProprieta.range);
            range_label.setTooltip(new Tooltip(metadataProprieta.range));
        }

        //distFunc
        refreshDistanceChoicesForType(metadataProprieta.tipo);

        listenersSetUp();
        statusVisualizer();
    }

    /**
     * Si occupa di gestire i listenere dei vari choiceBox e selectionBox
     */
    private void listenersSetUp() {
        //il tipo selezionabile d
        tipo_box.valueProperty().addListener((obs, oldValue, newValue) -> {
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
                status.remove(MOD_REQ);
            }
            statusVisualizer();
        });
        dist_func_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;
            metadataProprieta.funzionedistanza = newValue.toString();
        });
        opzionale_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.opzionale = newValue;
        });

        strong_range_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.strongRange = newValue;
        });
    }

    /**
     * Si occupa di mostrare la finestra di dialogo per la modifica del range, dato che potrebbe in alcuni casi eccedere
     * la lunghezza minima della colonna della tabella
     */
    public void editRange() {
        String oldValue = metadataProprieta.range == null ? "" : metadataProprieta.range;

        //setup dialog box
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Modifica range");
        dialog.setHeaderText("Aggiorna il range del metadato");

        //bottoni del dialog box
        ButtonType saveBtn = new ButtonType("Salva", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancBtn = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().setAll(saveBtn, cancBtn);

        //display vecchio valore
        Label oldLabel = new Label("Valore precedente:");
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


        //testo di warning per notifica errori range
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);


        //display textfield nuvo valore
        Label newLabel = new Label("Nuovo valore:");
        TextField newField = new TextField(oldValue);
        newField.setPromptText("Valori separati da ';' (es: a;b;c)");

        //creazione del layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(10));
        layout.getChildren().addAll(
                oldLabel,
                oldValueArea,
                newLabel,
                newField,
                errorLabel
        );
        dialog.getDialogPane().setContent(layout);

        //disabilito salva se il campo è vuoto o se composto da soli spazi
        Node saveNode = dialog.getDialogPane().lookupButton(saveBtn);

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

        // valida subito e ad ogni modifica
        validate.run();
        newField.textProperty().addListener((obs, oldV, newV) -> validate.run());

        //gestione bottone salva
        dialog.setResultConverter(button -> {
            if (button.equals(saveBtn)) {
                return newField.getText().trim();
            }
            return null;
        });

        //aggiorno variabili al click
        dialog.showAndWait().ifPresent(newValue -> {
            metadataProprieta.range = newValue;
            range_label.setText(newValue);
            range_label.setTooltip(new Tooltip(newValue));
            status.remove(MOD_REQ);
            oldRange = null;
            statusVisualizer();
        });
    }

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

        // se la distanza corrente non è più valida default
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


    /*
     * Getter e Setter
     */
    public MetadataProprieta getMetadataProprieta() {
        return metadataProprieta;
    }


}
