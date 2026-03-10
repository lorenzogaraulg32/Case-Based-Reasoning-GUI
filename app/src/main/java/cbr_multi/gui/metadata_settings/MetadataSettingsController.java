package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import static cbr_multi.gui.cambio_scene.AlertCollection.infoAlert;
import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus;
import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.AUTO_GENERATED;
import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.MISSING;

public class MetadataSettingsController extends ControllerGUI {

    public VBox metadata_table;
    public Label warn_label;
    public HBox mod_box;

    public RadioButton new_file_radio;
    public RadioButton mod_file_radio;
    //utile solo per il display del label per il warning di salvataggio modifiche
    private boolean isModified = false;

    @Override
    public void init() {
        if (getAppState().getConfigManager().getWorkingFileConfig() == null) {
        } else {
            if (metadata_table.getChildren().isEmpty()) {
                loadTable();
            }
        }
        refreshWarningText();
    }


    /*---------------------------------/
             GESTIONE EVENTI
    /---------------------------------*/
    public void onApplyModPressed() {
        List<MetadataProprieta> list = collectValidMetadataFromCards();
        if (new_file_radio.isSelected()) {
            if (getAppState().getConfigManager().saveOnNewFile(getNav())) {
                setModified(false);
            }
        } else if (mod_file_radio.isSelected()) {
            if (getAppState().getConfigManager().modCurrentFile(getNav())) {
                setModified(false);
            }
        } else {
            infoAlert("Modalita' non selezionata", "selezionare una modalita' per procedere ", "");
        }
        refreshWarningText();
        loadTable();
    }



    /*---------------------------------/
             GESTIONE TABELLA
    /---------------------------------*/

    private void loadTableHeader() {
        try {
            metadata_table.getChildren().add(new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-header.fxml")).load());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadTable() {
        metadata_table.getChildren().clear();
        loadTableHeader();
        File workingFile = getAppState().getConfigManager().getWorkingFileConfig();
        if (workingFile == null) {
            return;
        }
        Gson gson = new Gson();
        try {

            ArrayList<String> csvHeader = new CaseLoaderCSV(getAppState().getConfigManager().getFileCSV()).readHeaderANDFirstLineData().get(0);
            List<String> configLines = Files.readAllLines(workingFile.toPath());

            //ciclo per le colonne che sono sia nel csv che nel config
            for (String line : configLines) {
                MetadataProprieta metadata = gson.fromJson(line, MetadataProprieta.class);
                ArrayList<metadataStatus> status = new ArrayList<>();
                if (csvHeader.contains(metadata.nome)) {
                    csvHeader.remove(metadata.nome);
                } else {
                    status.add(MISSING);
                }
                metadata_table.getChildren().add(createMetadataCard(metadata, status));
            }
            //ciclo per le colonne che sono nel csv ma non nel config (aggiunte automaticamente con default values)
            for (int i = 0; i < csvHeader.size(); i++) {
                ArrayList<metadataStatus> status = new ArrayList<>();
                status.add(AUTO_GENERATED);
                MetadataProprieta metadata = MetadataProprieta.defaults();
                metadata.nome = csvHeader.get(i);
                metadata_table.getChildren().add(createMetadataCard(metadata, status));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * @param metadata metadata da rappresentare
     * @param status   lista di stati del metadata
     * @return l'hbox che rapresenta il metadato graficamente
     * @throws IOException IOException se il file FXML della card non puo' essere caricato
     */
    private HBox createMetadataCard(MetadataProprieta metadata, ArrayList<metadataStatus> status) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-card.fxml"));
        HBox card = fxmlLoader.load();
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        MetadataSettingsCardController cardController = fxmlLoader.getController();
        cardController.setFields(metadata, card, status, getAppState().getConfigManager());
        cardController.setNav(getNav());
        card.getProperties().put("controller", cardController);
        return card;
    }




    /*---------------------------------/
              UPDATE GRAFICI
    /---------------------------------*/

    private void refreshWarningText() {
        if (getAppState().getConfigManager().getWorkingFileConfig() == null) {
            mod_box.setDisable(true);
            warn_label.setText("Caricare un file di configurazione!");
            warn_label.setVisible(true);
            this.warn_label.setStyle("-fx-font-size: 14px");
        } else {
            mod_box.setDisable(false);
            warn_label.setText("Applicare le modifiche prima di continuare");
            modFileRadioButtonRefresh();
        }
        if (isModified()) warn_label.setVisible(true);
        else warn_label.setVisible(false);
    }

    private void modFileRadioButtonRefresh() {
        if (getAppState().getConfigManager().isDefaultGenerated()) {
            mod_file_radio.setDisable(true);
        } else {
            mod_file_radio.setDisable(false);
        }
    }

    public void onNewFileSelected() {
        new_file_radio.setSelected(true);
        mod_file_radio.setSelected(false);
    }

    public void onModFileSelected() {
        new_file_radio.setSelected(false);
        mod_file_radio.setSelected(true);
    }




    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    /**
     * @param filter filtraggio colonne missing se true, tutte altrimenti
     * @return lista di metadataProprietà presente nella Tabella
     */
    public List<MetadataProprieta> collectValidMetadataFromCards() {
        List<MetadataProprieta> metadataCollection = new ArrayList<>();
        for (Node node : metadata_table.getChildren()) {
            if (!(node instanceof HBox)) continue;
            Object c = node.getProperties().get("controller");
            if (c instanceof MetadataSettingsCardController controller) {
                metadataCollection.add(controller.getMetadataProprieta());
            }
        }
        return metadataCollection;
    }



    /*---------------------------------/
             Getter e setter
    /---------------------------------*/

    public boolean isModified() {
        return isModified;
    }

    public void setModified(boolean modified) {
        isModified = modified;
    }
}



