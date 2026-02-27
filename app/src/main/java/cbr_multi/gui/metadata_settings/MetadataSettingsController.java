package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.appState.AppState;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.loader.MetadataLoaderJson;
import com.google.gson.Gson;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.List;

public class MetadataSettingsController extends ControllerGUI {

    public VBox metadata_table;


    @Override
    public void init() {
        if(getAppState().getConfigManager().getUploadedFileConfig() == null) {
            //mostrare scena con richiesta del file di configurazione
        }
    }


    private void loadMetadataIntoCards(File jsonFile) throws Exception {
        metadata_table.getChildren().clear();

        List<String> lines = java.nio.file.Files.readAllLines(jsonFile.toPath());
        Gson gson = new Gson();

        for (String line : lines) {
            if (line == null || line.isBlank()) continue;

            //estraggo i metadati dal file tramite gson
            MetadataProprieta m = gson.fromJson(line, MetadataProprieta.class);

            //creo la riga della tabella
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings-card.fxml"));
            Node card = fxmlLoader.load();
            MetadataSettingsCardController cardController = fxmlLoader.getController();
            cardController.setFields(m);

            //aggiungo la riga alla tabella
            metadata_table.getChildren().add(card);
        }
    }

}



