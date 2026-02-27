package cbr_multi.gui.metadata_settings;

import cbrlib.metadata.MetadataProprieta;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;

public class MetadataSettingsCardController {

    public Label nome_label;
    public ChoiceBox tipo_box;
    public Label stato_label;

    MetadataProprieta metadataProprieta;

    public void setFields(MetadataProprieta metadataProprieta) {
        this.metadataProprieta = metadataProprieta;
        this.nome_label.setText(metadataProprieta.nome);
        this.tipo_box.getItems().addAll("Stringa", "Numerico", "Composito");
    }


}
