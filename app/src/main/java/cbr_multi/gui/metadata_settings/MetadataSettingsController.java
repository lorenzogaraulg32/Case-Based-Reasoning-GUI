package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.List;

public class MetadataSettingsController extends ControllerGUI {

    public VBox metadata_table;
    public Label warn_label;
    public HBox mod_box;


    @Override
    public void init() {
        System.out.println("in init");
        if (getAppState().getConfigManager().getWorkingFileConfig() == null) {
            noConfig();
        } else {
            siConfig();
            if (metadata_table.getChildren().isEmpty()) {
                loadMetadataIntoCards(getAppState().getConfigManager().getWorkingFileConfig());
            }
        }
    }

    private void noConfig() {
        System.out.println("in no config");
        mod_box.setDisable(true);
        warn_label.setVisible(true);
    }

    private void siConfig() {
        System.out.println("in si config");
        mod_box.setDisable(false);
        warn_label.setVisible(false);
    }


    public void loadMetadataIntoCards(File jsonFile) {
        metadata_table.getChildren().clear();

        try {
            List<String> lines = java.nio.file.Files.readAllLines(jsonFile.toPath());
            Gson gson = new Gson();

            for (String line : lines) {
                //estraggo i metadati dal file tramite gson
                MetadataProprieta m = gson.fromJson(line, MetadataProprieta.class);

                //creo la riga della tabella
                FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/metadata-settings/metadata-settings-card.fxml"));
                Node card = fxmlLoader.load();
                MetadataSettingsCardController cardController = fxmlLoader.getController();
                cardController.setFields(m);

                //aggiungo la riga alla tabella
                metadata_table.getChildren().add(card);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}



