package cbr_multi.gui.files;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ConfigManager;
import cbr_multi.gui.managers.FileManager;
import cbr_multi.gui.utility.ControllerBridge;
import cbrlib.metadata.loader.MetadataLoaderJson;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

import static cbr_multi.gui.utility.AlertFactory.incompatibleFileAlert;
import static cbr_multi.gui.utility.AlertFactory.invalidFileAlert;

public class FilesUploadController extends ControllerGUI implements ControllerBridge {


    private final String DATAPACK_INVALID = "Non e' possibile generare il datapack, controllare di aver caricato i files, la loro correttezza e di aver salvato le modifiche";
    private final String DATAPACK_ALREADY_EXISTING = "Il dataPack e' stato generato, una nuova pressione sovrascrivera' l'attuale!";
    private final String DATAPACK_OK = "E' Possibile generare il dataPack";

    public Label csv_label;
    public Button csv_btn;
    public Label config_label;
    public Button config_btn;
    public Label datapack_label;
    public Button datapack_btn;

    public Label default_conf_label;
    public Button default_conf_btn;


    @Override
    public void init() {
        updateCsvSection();
        updateConfigSection();
        updateDatapackSection();
    }

    //viene eseguito a seguito del caricamento di un qualsiasi file oppure alla generazione del default
    @Override
    public void refresh() {
        updateCsvSection();
        updateConfigSection();
        updateDatapackSection();
    }





    /*---------------------------------/
              GESTIONE EVENTI
    /---------------------------------*/

    /**
     * Caricamento del CSV
     */
    public void onNewCSVClick() {
        FileManager fileManager = getMainManager().getFileManager();
        File file = fileSelector("csv");
        if (!fileManager.isUsableFile(file)) return;

        try {
            if (!fileManager.canLoadNewCsv(file)) return;

            //Al caricamento di un nuovo csv viene eliminata la configurazione precedente
            getMainManager().resetConfiguration();

            fileManager.setFileCSV(file);
            fileManager.readAllCSV();
        } catch (Exception e) {
            e.printStackTrace();
            fileManager.setFileCSV(null);
            fileManager.getCSVRows().clear();
            getMainManager().getConfigManager().setDataPackEnabled(false);
        }
        updateMetadataConfigTable(getNav());
        refresh();

    }

    /**
     * Caricamento file di configurazione
     */
    public void onNewConfigClick() {
        FileManager fileManager = getMainManager().getFileManager();

        if (fileManager.getFileCSV() == null) return;
        if (!fileManager.canOverrideConfig()) return;

        File file = fileSelector("json");
        if (!fileManager.isUsableFile(file)) return;

        try {

            //Tentativo di caricamento metadati, se il file è malformato Eccezzione, caricamento non consentito per ora
            MetadataLoaderJson metaLoader = new MetadataLoaderJson(file);

            metaLoader.loadConfig();

            getMainManager().resetConfiguration();
            fileManager.generateWorkingFile(file);
            fileManager.setUploadedFileConfig(file);
            fileManager.setDefaultGenerated(false);
        } catch (Exception e) {
            //Eccezzione: JSON non valido / non leggibile
            e.printStackTrace();
            fileManager.setUploadedFileConfig(null);
            fileManager.setWorkingFileConfig(null);
            incompatibleFileAlert();
        }
        updateMetadataConfigTable(getNav());
        refresh();
    }

    /**
     * Generazione File di configurazione di default
     */
    public void onDefaultClicked() throws IOException {
        FileManager fileManager = getMainManager().getFileManager();

        if (fileManager.getFileCSV() == null) return;
        if (!fileManager.canOverrideConfig()) return;

        try {
            getMainManager().resetConfiguration();
            fileManager.generateDefaultConfig();
        } catch (Exception e) {
            e.printStackTrace();
        }
        updateMetadataConfigTable(getNav());
        refresh();
    }

    /**
     * Genera il datapack, se è possibile
     */
    public void onGenerateDataPackClick() {
        ConfigManager configManager = getMainManager().getConfigManager();
        FileManager fileManager = getMainManager().getFileManager();

        if (!configManager.isDataPackEnabled()) return;
        configManager.loadDataPack(fileManager, getNav());
        updateMetadataConfigTable(getNav());
        refresh();
    }


    /*---------------------------------/
              UPDATE GRAFICI
    /---------------------------------*/

    private void updateCsvSection() {
        File csvFile = getMainManager().getFileManager().getFileCSV();
        if (csvFile == null) {
            csv_label.setText("Selezionare CSV da caricare");
            return;
        }
        csv_label.setText(csvFile.getAbsolutePath());
        config_btn.setDisable(false);
        config_label.setText("Selezionare config da caricare");

    }

    private void updateDatapackSection() {
        ConfigManager configManager = getMainManager().getConfigManager();
        FileManager fileManager = getMainManager().getFileManager();

        configManager.checkDatapack(fileManager, getNav());
        if (configManager.isDataPackEnabled()) {
            datapack_label.getStyleClass().removeAll("good", "bad");
            datapack_label.getStyleClass().add("good");
            datapack_btn.setDisable(false);
            datapack_label.setText(DATAPACK_OK);
        } else {
            datapack_label.getStyleClass().removeAll("good", "bad");
            datapack_label.getStyleClass().add("bad");
            datapack_btn.setDisable(true);
            datapack_label.setText(DATAPACK_INVALID);
        }

        if (configManager.getPackData() != null) {
            datapack_label.setText(DATAPACK_ALREADY_EXISTING);
        }
    }

    private void updateConfigSection() {
        File configFile = getMainManager().getFileManager().getUploadedFileConfig();
        File csvFile = getMainManager().getFileManager().getFileCSV();
        if (csvFile == null) {
            default_conf_btn.setDisable(true);
            config_btn.setDisable(true);
            default_conf_label.setText("Carica prima il CSV");
            config_label.setText("Carica prima il CSV");
            return;
        }

        if (configFile != null) {
            config_label.setText(configFile.getAbsolutePath());
        }else{
            config_label.setText("Selezionare file di configurazione da caricare");
        }

        if (getMainManager().getFileManager().isDefaultGenerated()) {
            default_conf_btn.setDisable(true);
            default_conf_label.setText("File gia' creato");
            config_label.setText("Selezionare file di configurazione da caricare (Questo eliminera' il file di default!!)");
        } else {
            default_conf_btn.setDisable(false);
            default_conf_label.setText("E' possibile generare una configurazione di default. Attenzione, questa azione rimuovera' il file di configurazione se presente");
        }
    }

    /**
     * Si occupa di aggiornare la view "Impostazione dei metadati" dall'esterno
     */


    /**
     * Si occupa di aprire la finestra di dialogo per permettere all'utente di selezionare il file che gli serve
     * Se il file selezionato non termina con l'estensione giusta non viene caricato in memoria
     *
     * @param type estensione del file da recuperare
     * @return file caricato se tutto va bene, null altrimenti
     */
    private File fileSelector(String type) {
        //Finestra per la selezione del file
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleziona file " + type);
        fc.getExtensionFilters().addAll(new FileChooser.ExtensionFilter(type.toUpperCase(), "*." + type, "*." + type.toUpperCase()), new FileChooser.ExtensionFilter("Tutti i file", "*.*"));
        Stage stage = getNav().getStage();
        File file = fc.showOpenDialog(stage);

        if (file == null) return null;


        if (!file.getName().toLowerCase().endsWith("." + type.toLowerCase())) {
            invalidFileAlert(type);
            return null;
        }

        return file;
    }

}
