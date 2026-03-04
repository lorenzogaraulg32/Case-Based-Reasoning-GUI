package cbr_multi.gui.metadata_settings;

import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;

public class MetadataSettingsCardController {

    MetadataProprieta metadataProprieta;
    public Node card;
    public metadataStatus status;

    public Label nome_label;
    public ChoiceBox tipo_box;
    public Label opzionale_label;
    public Label range_label;
    public Label strong_range_label;
    public Label dist_func_label;
    public Label stato_label;


    public void setFields(MetadataProprieta metadataProprieta, Node card, metadataStatus status) {
        this.card = card;
        this.status = status;
        this.metadataProprieta = metadataProprieta;
        this.nome_label.setText(metadataProprieta.nome);
        if (metadataProprieta.opzionale) {
            this.opzionale_label.setText("opzionale");
        } else {
            this.opzionale_label.setText("non opzionale");
        }
        this.range_label.setText(metadataProprieta.range);
        this.strong_range_label.setText(metadataProprieta.strongRange.toString());
        this.dist_func_label.setText(metadataProprieta.funzionedistanza);
        selectionBoxSetUp();
        onCheckClicked();
    }

    private void selectionBoxSetUp() {
        this.tipo_box.getItems().clear();
        this.tipo_box.getItems().addAll("Stringa", "Numero", "Composito");
        switch (metadataProprieta.tipo) {
            case "stringa" -> tipo_box.setValue("Stringa");
            case "numero" -> tipo_box.setValue("Numero");
            case "composito" -> tipo_box.setValue("Composito");
        }

        tipo_box.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;
            if (newValue.equals("Stringa")) {
                metadataProprieta.tipo = "stringa";
            } else if (newValue.equals("Numero")) {
                metadataProprieta.tipo = "numero";
            } else if (newValue.equals("Composito")) {
                metadataProprieta.tipo = "composito";
            }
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
