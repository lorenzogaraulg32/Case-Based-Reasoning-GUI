package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MetadataSettingsController extends ControllerGUI {

    public VBox metadata_table;
    public Label warn_label;
    public HBox mod_box;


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
                Node card = fxmlLoader.load();

                if (csvHeader.contains(m.nome)) {
                    card.getStyleClass().removeAll("meta", "ok", "no-csv", "no-config");
                    card.getStyleClass().addAll("meta", "ok");
                    csvHeader.remove(m.nome);
                } else {
                    card.getStyleClass().removeAll("meta", "ok", "no-csv", "no-config");
                    card.getStyleClass().removeAll("ok", "no-csv", "no-config");
                    card.getStyleClass().addAll("meta", "no-csv");
                }


                MetadataSettingsCardController cardController = fxmlLoader.getController();
                cardController.setFields(m);

                //aggiungo la riga alla tabella
                metadata_table.getChildren().add(card);
            }
            for (int i = 0; i < csvHeader.size(); i++) {
                //devo generare la colonna di default in base all'header
                MetadataProprieta m = MetadataProprieta.defaults();
                m.nome = csvHeader.get(i);
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-card.fxml"));
                Node card = fxmlLoader.load();
                card.getStyleClass().removeAll("meta", "ok", "no-csv", "no-config");
                card.getStyleClass().addAll("meta", "no-config");
                MetadataSettingsCardController cardController = fxmlLoader.getController();
                cardController.setFields(m);
                metadata_table.getChildren().add(card);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Metodi grafici per aggiornare la view in base a se il file di config è caricato o meno
    private void noConfig() {
        mod_box.setDisable(true);
        warn_label.setVisible(true);
    }

    private void siConfig() {
        mod_box.setDisable(false);
        warn_label.setVisible(false);
    }

}



