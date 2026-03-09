package cbr_multi.gui.files;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.appState.ConfigManager;
import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.metadata_settings.MetadataSettingsController;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoaderJson;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

import static cbr_multi.gui.cambio_scene.AlertCollection.invalidFile;

public class FilesUploadController extends ControllerGUI {

    //componenti della scena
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
        updateLabelsAndBtn();
    }




    /*---------------------------------/
              GESTIONE EVENTI
    /---------------------------------*/

    /**
     * Caricamento del CSV
     */
    public void onNewCSVClick() {

        ConfigManager configManager = getAppState().getConfigManager();

        File file = fileSelector("csv");
        if (!configManager.isUsableFile(file)) return;

        try {
            if (!configManager.canLoadNewCsv(file)) return;

            //Mini validazione del csv, se CSV non valido: ECCEZIONE
            CaseLoaderCSV loader = new CaseLoaderCSV(file);
            loader.readHeaderANDFirstLineData();
            configManager.setFileCSV(file);

            //Al caricamento di un nuovo csv viene eliminata la configurazione precedente
            configManager.clearConfigState();
            refreshGui();

        } catch (Exception e) {
            configManager.setFileCSV(null);
            configManager.setDataPackEnabled(false);
            refreshGui();
        }
    }

    /**
     * Caricamento file di configurazione
     */
    public void onNewConfigClick(MouseEvent mouseEvent) throws IOException {

        ConfigManager configManager = getAppState().getConfigManager();

        if (configManager.getFileCSV() == null) return;
        if (!configManager.canOverrideConfig()) return;

        File file = fileSelector("json");
        if (!configManager.isUsableFile(file)) return;

        try {
            //Tentativo di caricamento metadati, se il file è malformato Eccezzione, caricamento non consentito per ora
            MetadataLoaderJson metaLoader = new MetadataLoaderJson(file);
            metaLoader.loadConfig();
            if (configManager.isDefaultGenerated()) configManager.clearConfigState();
            configManager.setUploadedFileConfig(file);
            configManager.generateWorkingFile(file);
            configManager.setDefaultGenerated(false);
            refreshGui();
        } catch (Exception e) {
            //Eccezzione: JSON non valido / non leggibile / incompatibile con il CSV
            invalidFile();
            refreshGui();
        }
    }

    /**
     * Generazione File di configurazione di default
     */
    public void onDefaultClicked() throws IOException {

        ConfigManager configManager = getAppState().getConfigManager();

        if (configManager.getFileCSV() == null) return;
        if (!configManager.canOverrideConfig()) return;

        try {
            configManager.clearConfigState();
            File defaultFile = configManager.generateDefaultConfig();
            configManager.setWorkingFileConfig(defaultFile);
            configManager.setDefaultGenerated(true);
            refreshGui();
        } catch (Exception e) {
            refreshGui();
            e.printStackTrace();
        }
    }


    public void onGenerateDataPackClick(MouseEvent mouseEvent) {
        ConfigManager configManager = getAppState().getConfigManager();
        if (!configManager.isDataPackEnabled()) return;

        configManager.loadDataPack();

    }



    /*---------------------------------/
              FILE SELECTOR
    /---------------------------------*/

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

        //se non viene selezionato nessun file ritorno null
        if (file == null) return null;

        //validazione del file caricato
        String fileName = file.getName().toLowerCase();

        if (!fileName.endsWith("." + type.toLowerCase())) {

            // Mostro messaggio di errore
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Errore file");
            alert.setHeaderText("Tipo di file non valido");
            alert.setContentText("Seleziona un file ." + type);
            alert.showAndWait();

            return null;
        }

        //il file è caricato in memoria una volta arrivati qua
        //test per verificare il percorso del file:
        System.out.println(file.getAbsolutePath());
        System.out.println(file.getName());
        return file;
    }






    /*---------------------------------/
              UPDATE GRAFICI
    /---------------------------------*/

    private void refreshGui() {
        tryToUpdateMetadataView();
        updateLabelsAndBtn();
    }

    /**
     * Aggiorna la gui in base allo stato dei files caricati
     */
    public void updateLabelsAndBtn() {
        ConfigManager configManager = getAppState().getConfigManager();
        updateCsvSection(configManager);
        updateConfigSection(configManager);
        updateDatapackSection(configManager);
    }

    private void updateCsvSection(ConfigManager configManager) {
        File csvFile = configManager.getFileCSV();
        if (csvFile == null) {
            csv_label.setText("Selezionare CSV da caricare");
            return;
        }
        csv_label.setText(csvFile.getAbsolutePath());
        config_btn.setDisable(false);
        config_label.setText("Selezionare config da caricare");

    }

    private void updateDatapackSection(ConfigManager configManager) {
        if (configManager.isDataPackEnabled()) {
            System.out.println("Is datapack enabled");
            datapack_label.getStyleClass().removeAll("good", "bad");
            datapack_label.getStyleClass().add("good");
            datapack_btn.setDisable(false);
            datapack_label.setText("E' Possibile generare il dataPack");
        } else {
            System.out.println("Is NOT datapack enabled");
            datapack_label.getStyleClass().removeAll("good", "bad");
            datapack_label.getStyleClass().add("bad");
            datapack_btn.setDisable(true);
            datapack_label.setText("Non e' possibile generare il datapack, controllare di aver caricato i files e la correttezza del file di configurazione");
        }
    }

    private void updateConfigSection(ConfigManager configManager) {
        File configFile = configManager.getUploadedFileConfig();
        File csvFile = configManager.getFileCSV();
        if (csvFile == null) {
            default_conf_btn.setDisable(true);
            config_btn.setDisable(true);
            default_conf_label.setText("Carica prima il CSV");
            config_label.setText("Carica prima il CSV");
            return;
        }

        if (configFile != null) {
            config_label.setText(configFile.getAbsolutePath());
            return;
        }

        if (configManager.isDefaultGenerated()) {
            default_conf_btn.setDisable(true);
            default_conf_label.setText("File gia' creato");
            config_label.setText("Selezionare file di configurazione da caricare (Questo eliminera' il file di default!!)");
        } else {
            default_conf_btn.setDisable(false);
            default_conf_label.setText("E' possibile generare una configurazione di default. Attenzione, questa azione rimuovera' il file di configurazione se presente");
            config_label.setText("Selezionare file di configurazione da caricare");
        }
    }

    /**
     * Si occupa di aggiornare la view "Impostazione dei metadati" se è stato caricato un nuovo file di config o se la scena è già stata visualizzata
     */
    private void tryToUpdateMetadataView() {
        Navigator.CachedView cachedView = getNav().getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView == null) {
            //switch rapido per caricare la metadataSettingsView e poter validare correttamente il checkDatapack
            getNav().showMetadataSettings();
            getNav().showFiles();
        }
        if (cachedView != null) {

            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.loadMetadataIntoCards();
            getAppState().getConfigManager().checkDatapack(metadataSettingsController.collectValidMetadataFromCards());
        }
    }


}
