package cbr_multi.gui.metadata_settings;

import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;

public class MetadataSettingsCardController {


    ArrayList<String> tipiConsentiti = LoaderPluginable.getCommonName(PluginableType.MetadataType.label);
    ArrayList<String> distanceConsentiti = LoaderPluginable.getCommonName(PluginableType.FeatureDistanceFunction.label);


    MetadataProprieta metadataProprieta;
    public Node card;
    public metadataStatus status;

    public Label nome_label;
    public ChoiceBox tipo_box;
    public CheckBox opzionale_box;
    public HBox range_hBox;
    public Label range_label;
    public Button edit_btn;
    public CheckBox strong_range_box;
    public ChoiceBox dist_func_box;
    public Label stato_label;


    /**
     * Impostazione iniziale della card
     *
     * @param metadataProprieta metadato da visualizzare
     * @param card              nodo grafico della card
     * @param status            stato iniziale del metadato (vedi enum {@link metadataStatus})
     */
    public void setFields(MetadataProprieta metadataProprieta, Node card, metadataStatus status) {
        //imposto variabili
        this.card = card;
        this.status = status;
        this.metadataProprieta = metadataProprieta;
        distanceConsentiti.add("default");

        //nome
        this.nome_label.setText(metadataProprieta.nome);

        //tipo
        this.tipo_box.getItems().setAll(tipiConsentiti);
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
        this.dist_func_box.getItems().setAll(distanceConsentiti);
        this.dist_func_box.getSelectionModel().select(metadataProprieta.funzionedistanza);
        listenersSetUp();
        onCheckClicked();
    }

    /*
     * SetUp dei listener
     */

    private void listenersSetUp() {
        tipo_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;
            metadataProprieta.tipo = newValue.toString();
            onCheckClicked();
        });
        dist_func_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;
            metadataProprieta.funzionedistanza = newValue.toString();
            onCheckClicked();
        });
        opzionale_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.opzionale = newValue;
            onCheckClicked();
        });

        strong_range_box.selectedProperty().addListener((obs, oldValue, newValue) -> {
            metadataProprieta.strongRange = newValue;
            onCheckClicked();
        });
    }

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


    /*
     * Validazione campi metadataProprieta
     */
    //todo: validazione seria
    public void onCheckClicked() {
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

    //todo: modificare la label dello stato qua
    public void statusVisualizer() {
        if (!card.getStyleClass().contains("meta")) card.getStyleClass().add("meta");
        card.getStyleClass().removeAll("ok", "mod-req", "no-csv");
        switch (status) {
            case OK -> card.getStyleClass().add("ok");
            case NON_IN_CSV -> card.getStyleClass().add("no-csv");
            case MOD_REQ -> card.getStyleClass().add("mod-req");
        }
    }


    public enum metadataStatus {
        OK, NON_IN_CSV, MOD_REQ
    }


    public MetadataProprieta getMetadataProprieta() {
        return metadataProprieta;
    }

    public metadataStatus getStatus() {
        return status;
    }


}
