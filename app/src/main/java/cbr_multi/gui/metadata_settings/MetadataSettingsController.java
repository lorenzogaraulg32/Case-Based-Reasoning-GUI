package cbr_multi.gui.metadata_settings;

import cbr_multi.gui.ControllerGUI;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

import static cbr_multi.gui.cambio_scene.AlertCollection.infoAlert;
import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus;
import static cbr_multi.gui.metadata_settings.MetadataSettingsCardController.metadataStatus.*;

public class MetadataSettingsController extends ControllerGUI {

    public VBox metadata_table;

    public Label warn_label;
    public HBox mod_box;

    public RadioButton new_file_radio;
    public RadioButton mod_file_radio;

    //scrollPane
    public ScrollBar externalScrollbar;
    public ScrollPane scrollPane;
    private boolean scrollListenersInitialized = false;

    //utile solo per il display del label per il warning di salvataggio modifiche
    private boolean isModified = false;

    @Override
    public void init() {
        if (!(getAppState().getConfigManager().getWorkingFileConfig() == null)) {
            if (metadata_table.getChildren().isEmpty()) {
                loadTable();

            }
        }
        if (!scrollListenersInitialized) {
            scrollBarListeners();
            scrollListenersInitialized = true;
        }
        customScrollBar();
        refreshWarningText();

    }


    /*---------------------------------/
             GESTIONE EVENTI
    /---------------------------------*/
    public void onApplyModPressed() {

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

    public void loadTable() {
        metadata_table.getChildren().clear();
        File workingFile = getAppState().getConfigManager().getWorkingFileConfig();
        if (workingFile == null) {
            return;
        }
        Gson gson = new Gson();
        try {

            ArrayList<String> csvHeader = new CaseLoaderCSV(getAppState().getConfigManager().getFileCSV()).readHeaderANDFirstLineData().get(0);
            Set<String> added = new HashSet<>();
            List<String> configLines = Files.readAllLines(workingFile.toPath());

            //ciclo per le colonne che sono sia nel csv che nel config
            for (String line : configLines) {
                MetadataProprieta metadata = gson.fromJson(line, MetadataProprieta.class);
                EnumSet<metadataStatus> status = EnumSet.noneOf(metadataStatus.class);
                if (csvHeader.contains(metadata.nome)) {
                    csvHeader.remove(metadata.nome);
                    added.add(metadata.nome);
                } else {
                    if (added.contains(metadata.nome)) {
                        status.add(DUPLICATE);
                    } else {
                        status.add(MISSING);
                    }
                }

                metadata_table.getChildren().add(createMetadataCard(metadata, status));

                Separator separator = new Separator();
                separator.getStyleClass().add("black");
                metadata_table.getChildren().add(separator);
            }
            //ciclo per le colonne che sono nel csv ma non nel config (aggiunte automaticamente con default values)
            for (int i = 0; i < csvHeader.size(); i++) {
                EnumSet<metadataStatus> status = EnumSet.noneOf(metadataStatus.class);
                status.add(AUTO_GENERATED);
                MetadataProprieta metadata = MetadataProprieta.defaults();
                metadata.nome = csvHeader.get(i);
                metadata_table.getChildren().add(createMetadataCard(metadata, status));
            }
        } catch (Exception IOException) {
            System.out.println("FXML PATH IS INCORRECT - Metadata Settings");
            IOException.printStackTrace();
        }
    }

    /**
     * @param metadata metadata da rappresentare
     * @param status   lista di stati del metadata
     * @return l'hbox che rapresenta il metadato graficamente
     * @throws IOException IOException se il file FXML della card non puo' essere caricato
     */
    private HBox createMetadataCard(MetadataProprieta metadata, EnumSet<metadataStatus> status) throws IOException {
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

    public void refreshWarningText() {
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

    private void customScrollBar() {
        int maxVisibleRows = 10;

        int rows = metadata_table.getChildren().size();
        double visibleAmount = Math.min(rows, maxVisibleRows);
        double maxScroll = Math.max(0, rows - visibleAmount);

        externalScrollbar.setMin(0);
        externalScrollbar.setMax(maxScroll);
        externalScrollbar.setVisibleAmount(visibleAmount);
        externalScrollbar.setUnitIncrement(1);
        externalScrollbar.setBlockIncrement(visibleAmount);
    }

    private void scrollBarListeners() {
        externalScrollbar.valueProperty().addListener((obs, oldVal, newVal) -> {
            double maxScroll = externalScrollbar.getMax();

            if (maxScroll <= 0) {
                scrollPane.setVvalue(0);
            } else {
                scrollPane.setVvalue(newVal.doubleValue() / maxScroll);
            }
        });

        scrollPane.vvalueProperty().addListener((obs, oldVal, newVal) -> {
            double maxScroll = externalScrollbar.getMax();

            if (maxScroll <= 0) {
                externalScrollbar.setValue(0);
            } else {
                externalScrollbar.setValue(newVal.doubleValue() * maxScroll);
            }
        });
    }




    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    /**
     * @param filter filtraggio colonne missing se true, tutte altrimenti
     * @return lista di metadataProprietà presente nella Tabella
     */
    public List<MetadataProprieta> collectMetadataFromCards() {
        List<MetadataProprieta> metadataCollection = new ArrayList<>();
        for (Node node : metadata_table.getChildren()) {
            if (!(node instanceof HBox)) continue;
            Object c = node.getProperties().get("controller");
            if (c instanceof MetadataSettingsCardController controller) {
                //recupero solo i metadati validi!
                if (!controller.getStatus().contains(MISSING) && !controller.getStatus().contains(DUPLICATE)) {
                    MetadataProprieta metadata = controller.getMetadataProprieta();
                    metadataCollection.add(metadata);
                }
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



