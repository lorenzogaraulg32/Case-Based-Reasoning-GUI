package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus;
import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.AUTO_GENERATED;
import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.MISSING;

public class MetadataSettingsController extends ControllerGUI {

    public VBox metadata_table;
    public Label warn_label;
    public HBox mod_box;

    public RadioButton new_file_radio;
    public RadioButton mod_file_radio;


    @Override
    public void init() {
        if (getAppState().getConfigManager().getWorkingFileConfig() == null) {
            noConfig();
        } else {
            siConfig();
            if (metadata_table.getChildren().isEmpty()) {
                loadMetadataIntoCards();
            }
        }
    }

    /*
     * Gestione pulsante applicare modifiche
     */
    public void onApplyModPressed() {
        List<MetadataProprieta> list = collectMetadataFromCards();
        if (new_file_radio.isSelected()) {
            getAppState().getConfigManager().saveOnNewFile(list, getNav());
            if (getAppState().getConfigManager().isDefaultGenerated()) {
                getAppState().getConfigManager().setDefaultGenerated(false);
                siConfig();
            }
        } else if (mod_file_radio.isSelected()) {
            getAppState().getConfigManager().modCurrentFile(list, getNav());
        } else {
            getNav().infoAlert("Modalita' non selezionata", "selezionare una modalita' per procedere ", "");
        }
    }

    /*
     * Metodo che riempie la tabella
     */
    public void loadMetadataIntoCards() {
        metadata_table.getChildren().clear();
        loadTableHeader();
        if (getAppState().getConfigManager().getWorkingFileConfig() == null) {
            return;
        }
        Gson gson = new Gson();
        try {
            //header del csv
            ArrayList<String> csvHeader = new CaseLoaderCSV(getAppState().getConfigManager().getFileCSV()).readHeaderANDFirstLineData().get(0);
            //metadati presenti nel config
            List<String> lines = Files.readAllLines(Path.of(getAppState().getConfigManager().getWorkingFileConfig().getAbsolutePath()));

            for (String line : lines) {
                //estraggo dal file tramite gson
                MetadataProprieta m = gson.fromJson(line, MetadataProprieta.class);

                //creo la riga della tabella
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-card.fxml"));
                HBox card = fxmlLoader.load();
                HBox.setHgrow(card, Priority.ALWAYS);
                card.setMaxWidth(Double.MAX_VALUE);
                ArrayList<metadataStatus> status = new ArrayList<>();

                if (csvHeader.contains(m.nome)) {
                    csvHeader.remove(m.nome);
                } else {
                    status.add(MISSING);
                }

                //creazione card
                MetadataSettingsCardController cardController = fxmlLoader.getController();
                cardController.setFields(m, card, status, getAppState().getConfigManager());
                card.getProperties().put("controller", cardController);

                //aggiungo la riga alla tabella
                metadata_table.getChildren().add(card);
            }
            for (int i = 0; i < csvHeader.size(); i++) {
                //devo generare la colonna di default in base all'header
                ArrayList<metadataStatus> status = new ArrayList<>();
                status.add(AUTO_GENERATED);
                MetadataProprieta m = MetadataProprieta.defaults();
                m.nome = csvHeader.get(i);
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-card.fxml"));
                HBox card = fxmlLoader.load();
                HBox.setHgrow(card, Priority.ALWAYS);
                card.setMaxWidth(Double.MAX_VALUE);
                MetadataSettingsCardController cardController = fxmlLoader.getController();
                cardController.setFields(m, card, status, getAppState().getConfigManager());
                card.getProperties().put("controller", cardController);
                metadata_table.getChildren().add(card);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTableHeader() {
        try {
            metadata_table.getChildren().add(new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-header.fxml")).load());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /*
     *  Metodi grafici per aggiornare la view in base a se il file di config è caricato o meno
     */
    private void noConfig() {
        mod_box.setDisable(true);
        this.warn_label.setStyle("-fx-font-size: 14px");
    }

    private void siConfig() {
        mod_box.setDisable(false);
        warn_label.setText("I metadati mancanti nella configurazione sono stati aggiunti automaticamente \nApplicare le modifiche per salvarli su file!");
        this.warn_label.setStyle("-fx-font-size: 12px");
        if (getAppState().getConfigManager().isDefaultGenerated()) {
            mod_file_radio.setDisable(true);
        } else {
            mod_file_radio.setDisable(false);
        }
    }

    /*
     *  Metodi grafici per aggiornare radiobox (max 1 selezionato per volta)
     */
    public void onNewFileSelected() {
        new_file_radio.setSelected(true);
        mod_file_radio.setSelected(false);
    }

    public void onModFileSelected() {
        new_file_radio.setSelected(false);
        mod_file_radio.setSelected(true);
    }


    /**
     * @return lista di metadataProprietà presente nella Tabella
     */
    private List<MetadataProprieta> collectMetadataFromCards() {
        List<MetadataProprieta> metadataCollection = new ArrayList<>();
        for (Node n : metadata_table.getChildren()) {
            if (!(n instanceof HBox)) continue;
            Object c = n.getProperties().get("controller");
            if (c instanceof MetadataSettingsCardController controller) {
                metadataCollection.add(controller.getMetadataProprieta());
            }
        }
        return metadataCollection;
    }


}



