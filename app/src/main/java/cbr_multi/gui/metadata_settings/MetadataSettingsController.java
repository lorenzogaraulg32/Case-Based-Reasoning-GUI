package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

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


    public void loadMetadataIntoCards() {
        metadata_table.getChildren().clear();

        try {
            File fileCSV = getAppState().getConfigManager().getFileCSV();
            CaseLoaderCSV csvLoader = new CaseLoaderCSV(fileCSV);
            ArrayList<String> csvHeader = csvLoader.readHeaderANDFirstLineData().get(0);

            List<String> lines = Files.readAllLines(Path.of(getAppState().getConfigManager().getWorkingFileConfig().getAbsolutePath()));
            Gson gson = new Gson();

            for (String line : lines) {
                //estraggo i metadati dal file tramite gson
                MetadataProprieta m = gson.fromJson(line, MetadataProprieta.class);

                //creo la riga della tabella
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-card.fxml"));
                HBox card = fxmlLoader.load();
                HBox.setHgrow(card, Priority.ALWAYS);
                card.setMaxWidth(Double.MAX_VALUE);
                MetadataSettingsCardController.metadataStatus status;

                if (csvHeader.contains(m.nome)) {
                    status = MetadataSettingsCardController.metadataStatus.OK;
                    csvHeader.remove(m.nome);
                } else {
                    status = MetadataSettingsCardController.metadataStatus.NON_IN_CSV;

                }
                MetadataSettingsCardController cardController = fxmlLoader.getController();
                cardController.setFields(m, card, status);
                card.getProperties().put("controller", cardController);

                //aggiungo la riga alla tabella
                metadata_table.getChildren().add(card);
            }
            for (int i = 0; i < csvHeader.size(); i++) {
                //devo generare la colonna di default in base all'header
                MetadataProprieta m = MetadataProprieta.defaults();
                m.nome = csvHeader.get(i);
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-card.fxml"));
                HBox card = fxmlLoader.load();
                HBox.setHgrow(card, Priority.ALWAYS);
                card.setMaxWidth(Double.MAX_VALUE);
                MetadataSettingsCardController cardController = fxmlLoader.getController();
                cardController.setFields(m, card, MetadataSettingsCardController.metadataStatus.MOD_REQ);
                card.getProperties().put("controller", cardController);
                metadata_table.getChildren().add(card);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Metodi grafici per aggiornare la view in base a se il file di config è caricato o meno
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

    public void onNewFileSelected(MouseEvent mouseEvent) {
        new_file_radio.setSelected(true);
        mod_file_radio.setSelected(false);
    }

    public void onModFileSelected(MouseEvent mouseEvent) {
        new_file_radio.setSelected(false);
        mod_file_radio.setSelected(true);
    }

    public void onApplyModPressed() {
        if (new_file_radio.isSelected()) {
            saveOnNewFile();
        } else if (mod_file_radio.isSelected()) {
            modCurrentFile();
        } else {
            infoAlert("Modalita' non selezionata", "selezionare una modalita' per procedere ", "");
        }

    }

    private void modCurrentFile() {
        try {
            //modifico l'uploaded file
            File uploaded = getAppState().getConfigManager().getUploadedFileConfig();
            if (uploaded == null) return;
            //modifico anche il workingfile
            File working = getAppState().getConfigManager().getWorkingFileConfig();
            if (working == null) return;
            List<String> payload = serializeToJson();
            Files.write(working.toPath(), payload);
            Files.write(uploaded.toPath(), payload);
            infoAlert("Salvataggio Completato!", "Il file e' stato aggiornato", "Percorso:" + uploaded.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveOnNewFile() {
        try {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Salva configurazione metadati");
            fc.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("JSON", "*.json")
            );
            fc.setInitialFileName("metadata_config.json");

            File target = fc.showSaveDialog(getNav().getStage());
            if (target == null) return; //annullamento

            Files.write(target.toPath(), serializeToJson());

            if (getAppState().getConfigManager().isDefaultGenerated()) {
                getAppState().getConfigManager().setDefaultGenerated(false);
                siConfig();
            }
            //elimino il vecchio working file
            File wf = getAppState().getConfigManager().getWorkingFileConfig();
            if (wf != null) Files.deleteIfExists(wf.toPath());

            //update del nuovo file caricato (quello appena salvato)
            getAppState().getConfigManager().setUploadedFileConfig(target);

            //update del working file (copia di quello appena salvato)
            File workingFile = new File(target.getParent(), "config_working.json");
            Files.copy(target.toPath(), workingFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            getAppState().getConfigManager().setWorkingFileConfig(workingFile);

            infoAlert("Salvataggio Completato!", "Il file e' stato salvato", "Percorso:" + target.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /*
     *  Utils per salvataggio file modificati
     */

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

    private List<String> serializeToJson() {
        List<MetadataProprieta> list = collectMetadataFromCards();

        //3 - Serializzazione in json
        Gson gson = new Gson();
        List<String> lines = new ArrayList<>(list.size());
        for (MetadataProprieta m : list) {
            lines.add(gson.toJson(m));
        }
        return lines;
    }

    private void infoAlert(String title, String header, String body) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(body);
        alert.getButtonTypes().setAll(ButtonType.OK);
        alert.getDialogPane().lookupButton(ButtonType.OK).requestFocus();
        alert.showAndWait();
    }
}



