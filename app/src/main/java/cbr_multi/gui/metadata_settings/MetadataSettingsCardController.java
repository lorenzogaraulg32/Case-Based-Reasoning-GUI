package cbr_multi.gui.metadata_settings;

import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;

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
    public Label range_label;
    public Label strong_range_label;
    public ChoiceBox dist_func_box;
    public Label stato_label;


    public void setFields(MetadataProprieta metadataProprieta, Node card, metadataStatus status) {
        distanceConsentiti.add("default");
        this.card = card;
        this.status = status;
        this.metadataProprieta = metadataProprieta;

        this.nome_label.setText(metadataProprieta.nome);

        if (metadataProprieta.opzionale) {
            this.opzionale_box.setSelected(true);
        } else {
            this.opzionale_box.setSelected(false);
        }

        this.range_label.setText(metadataProprieta.range);
        this.strong_range_label.setText(metadataProprieta.strongRange.toString());

        this.tipo_box.getItems().addAll(tipiConsentiti);
        tipo_box.getSelectionModel().select(metadataProprieta.tipo);

        this.dist_func_box.getItems().addAll(distanceConsentiti);
        this.dist_func_box.getSelectionModel().select(metadataProprieta.funzionedistanza);
        selectionBoxSetUp();
        onCheckClicked();
    }

    private void selectionBoxSetUp() {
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
    }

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
