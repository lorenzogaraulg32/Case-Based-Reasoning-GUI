package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.appState.ConfigManager;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;

public class MetadataSettingsCardController {

    //enum per lo stato di un metadata proprietà
    public enum metadataStatus {
        OK, NON_IN_CSV, MOD_REQ
    }


    //reference al config managfer
    private ConfigManager configManager;

    //dati necessari
    private MetadataProprieta metadataProprieta;
    private Node card;
    private metadataStatus status;

    //campi grafici
    public Label nome_label;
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
    public void setFields(MetadataProprieta metadataProprieta, Node card, metadataStatus status, ConfigManager configManager) {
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
        } else {
            this.range_label.setText(metadataProprieta.range);
            range_label.setTooltip(new Tooltip(metadataProprieta.range));
        }

        //distFunc
        refreshDistanceChoicesForType(metadataProprieta.tipo);

        listenersSetUp();
        updateStatus();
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
            oldValueArea = new TextArea("unset");
        } else {
            oldValueArea = new TextArea(oldValue);
        }


        oldValueArea.setEditable(false);
        oldValueArea.setWrapText(true);
        oldValueArea.setPrefRowCount(3);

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
                newField
        );
        dialog.getDialogPane().setContent(layout);

        //disabilito salva se il campo è vuoto o se composto da soli spazi
        Node saveNode = dialog.getDialogPane().lookupButton(saveBtn);
        saveNode.disableProperty().bind(Bindings.createBooleanBinding(() -> newField.getText() == null || newField.getText().trim().isEmpty(), newField.textProperty()));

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
        });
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

    //todo: aggiungere messaggi per validazione, probabilmente richiede modifiche al range, il tipo è da togliere
    public void updateStatus() {
        this.stato_label.setStyle("-fx-font-size: 12px");
        if (!(this.status == metadataStatus.NON_IN_CSV)) {
            if (Metadata.isSupported(this.metadataProprieta.tipo)) {
                this.status = metadataStatus.OK;
                this.stato_label.setText("Valido");
            } else {
                this.status = metadataStatus.MOD_REQ;
                this.stato_label.setText("Tipo Invalido");
            }
        } else {
            this.stato_label.setText("Non presente nel CSV,\nverra' ignorato!");
            this.stato_label.setStyle("-fx-font-size: 11px");

        }
        statusVisualizer();
    }


    public void statusVisualizer() {
        if (!card.getStyleClass().contains("meta")) card.getStyleClass().add("meta");
        card.getStyleClass().removeAll("ok", "mod-req", "no-csv");
        switch (status) {
            case OK -> card.getStyleClass().add("ok");
            case NON_IN_CSV -> card.getStyleClass().add("no-csv");
            case MOD_REQ -> card.getStyleClass().add("mod-req");
        }
    }


    /*
     * Getter e Setter
     */
    public MetadataProprieta getMetadataProprieta() {
        return metadataProprieta;
    }

    public metadataStatus getStatus() {
        return status;
    }


}
