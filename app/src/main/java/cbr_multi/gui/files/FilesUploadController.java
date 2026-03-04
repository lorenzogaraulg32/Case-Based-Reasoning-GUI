package cbr_multi.gui.files;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.metadata_settings.MetadataSettingsController;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoaderJson;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class FilesUploadController extends ControllerGUI {

    //componenti della scena
    public Label csv_label;
    public Button csv_btn;

    public Label config_label;
    public Button config_btn;

    public Label datapack_label;
    public Button datapack_btn;

    public Button default_conf_btn;
    public Label default_conf_label;

    @Override
    public void init() {
        updateLabelsAndBtn();
    }

    /**
     * Caricamento del CSV
     */
    public void onNewCSVClick(MouseEvent mouseEvent) {
        File file = fileSelector("csv");
        if (file == null || !file.exists() || file.length() == 0) return;
        try {
            //1 - Verifico se c'è gia un CSV caricato
            if (getAppState().getConfigManager().getFileCSV() != null) {
                // Controllo se sono uguali
                if (Files.mismatch(Path.of(getAppState().getConfigManager().getFileCSV().getAbsolutePath()), Path.of(file.getAbsolutePath())) == -1) {
                    //I files sono identici
                    return;
                } else {
                    //I files sono diversi, richiedo come proseguire
                    if (!warningOverride()) {
                        return;
                    }
                }
            }

            //2 - Mini validazione del csv, se CSV non valido: Eccezzione
            CaseLoaderCSV loader = new CaseLoaderCSV(file);
            loader.readHeaderANDFirstLineData();


            //3 - Se la validazione passa allora aggiorno la variabile che contiene il file
            getAppState().getConfigManager().setFileCSV(file);

            //4 - Se carico un nuovo CSV elimino il config precedente
            getAppState().getConfigManager().setUploadedFileConfig(null);

            //5 - Elimino anche il working file (come notificato le modifiche vanno perse)
            File wf = getAppState().getConfigManager().getWorkingFileConfig();
            if (wf != null) Files.deleteIfExists(wf.toPath());
            getAppState().getConfigManager().setWorkingFileConfig(null);

            //6 - Aggiorno variabili e gui
            getAppState().getConfigManager().setDefaultGenerated(false);

            getAppState().getConfigManager().setDataPackEnabled(false);

            tryToUpdateMetadataView();
            updateLabelsAndBtn();
        } catch (Exception e) {
            // Eccezzione = File non leggibile/CSV non valido
            getAppState().getConfigManager().setFileCSV(null);
            updateLabelsAndBtn();
        }
    }

    /**
     * Caricamento file di configurazione
     */
    public void onNewConfigClick(MouseEvent mouseEvent) throws IOException {
        //1 - Se il csv non è caricato allora lo notifico ed esco
        if (getAppState().getConfigManager().getFileCSV() == null) {

        }

        //1 - Verifico se c'è già un file caricato o quello di default
        File uploadedFile = getAppState().getConfigManager().getUploadedFileConfig();
        if (uploadedFile != null || getAppState().getConfigManager().isDefaultGenerated()) {
            if (!warningOverride()) {
                return;
            }
        }

        //2 - Recupero il file
        File file = fileSelector("json");
        if (file == null || !file.exists() || file.length() == 0) return;

        //3 - Se c'è gia un altro workingFile lo elimino
        File wf = getAppState().getConfigManager().getWorkingFileConfig();
        if (getAppState().getConfigManager().isDefaultGenerated() && wf != null) Files.deleteIfExists(wf.toPath());

        try {
            //4 - Tentativo di caricamento metadati, se il file è malformato Eccezzione
            MetadataLoaderJson metaLoader = new MetadataLoaderJson(file);
            metaLoader.loadConfig();

            //5 - Imposto il file appena caricato come file caricato per il manager
            getAppState().getConfigManager().setUploadedFileConfig(file);

            //6 - Creo una copia del file per permettere la modifica
            File workingFile = new File(file.getParent(), "config_working.json");
            Files.copy(file.toPath(), workingFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            getAppState().getConfigManager().setWorkingFileConfig(workingFile);

            //7 - Aggiornamento variabili e grafica
            getAppState().getConfigManager().setDefaultGenerated(false);
            tryToUpdateMetadataView();
            updateLabelsAndBtn();
        } catch (Exception e) {
            //Eccezzione: JSON non valido / non leggibile
            getAppState().getConfigManager().setUploadedFileConfig(null);
            updateLabelsAndBtn();
        }
    }

    /**
     * Generazione File di configurazione di default
     * Se era presente un file precedente viene tolto dalla memoria.
     */
    public void onDefaultClicked(MouseEvent mouseEvent) throws IOException {

        //1 - Verifico che ci sia il CSV
        if (getAppState().getConfigManager().getFileCSV() == null) {
            return;
        }


        //2 - Verifico se c'è già un file caricato o quello di default
        File uploadedFile = getAppState().getConfigManager().getUploadedFileConfig();
        if (uploadedFile != null ||   getAppState().getConfigManager().isDefaultGenerated()) {
            if (!warningOverride()) {
                return;
            }
        }
        try {
            //3 - Resetto variabili file caricati ed elimino il working file precedente
            getAppState().getConfigManager().setUploadedFileConfig(null);
            File wf = getAppState().getConfigManager().getWorkingFileConfig();
            if (wf != null) Files.deleteIfExists(wf.toPath());
            getAppState().getConfigManager().setWorkingFileConfig(null);

            //4 - recupero le prime due linee del CSV per permettere la creazione del file di default
            CaseLoaderCSV csvLoader = new CaseLoaderCSV(getAppState().getConfigManager().getFileCSV());
            ArrayList<ArrayList<String>> first2Line = csvLoader.readHeaderANDFirstLineData();

            //5 - Trigger eccezione per generare file di default
            MetadataLoaderJson metaLoader = new MetadataLoaderJson(null);
            try {
                metaLoader.checkHeader(first2Line);
            } catch (IllegalArgumentException ignored) {
                // è normale viene lanciata dopo la generazione del default
            }

            //6 - Recupero il file di default creato da MetadataLoaderJson
            File defaultFile = new File("default.json");

            // 6- Imposto variabili e aggiorno la GUI
            getAppState().getConfigManager().setWorkingFileConfig(defaultFile);
            getAppState().getConfigManager().setDefaultGenerated(true);
            tryToUpdateMetadataView();
            updateLabelsAndBtn();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Aggiorna la gui in base allo stato dei files caricati
     */
    public void updateLabelsAndBtn() {
        File csvFile = getAppState().getConfigManager().getFileCSV();
        File configFile = getAppState().getConfigManager().getUploadedFileConfig();
        if (csvFile == null) {
            csv_label.setText("Selezionare CSV da caricare");
            default_conf_btn.setDisable(true);
            default_conf_label.setText("Carica prima il CSV");
            config_btn.setDisable(true);
            config_label.setText("Carica prima il CSV");
        } else {
            csv_label.setText(csvFile.getAbsolutePath());
            config_btn.setDisable(false);
            config_label.setText("Selezionare config da caricare");
            if (getAppState().getConfigManager().isDefaultGenerated()) {
                default_conf_btn.setDisable(true);
                default_conf_label.setText("File gia' creato");
            } else {
                default_conf_btn.setDisable(false);
                default_conf_label.setText("E' possibile generare una configurazione di default. Attenzione, questa azione rimuovera' il file di configurazione se presente");
            }
        }
        if (configFile == null) {
            if (csvFile != null) {
                if (getAppState().getConfigManager().isDefaultGenerated()) {
                    config_label.setText("Selezionare file di configurazione da caricare (Questo eliminera' il file di default!!)");
                } else {
                    config_label.setText("Selezionare file di configurazione da caricare");
                }
            }
        } else {
            config_label.setText(configFile.getAbsolutePath());
        }

        if (getAppState().getConfigManager().isDataPackEnabled()) {
            datapack_label.getStyleClass().add("good");
            datapack_label.getStyleClass().remove("bad");
            datapack_btn.setDisable(false);
            datapack_label.setText("E' Possibile generare il dataPack");
        } else {
            datapack_label.getStyleClass().remove("good");
            datapack_label.getStyleClass().add("bad");
            datapack_btn.setDisable(true);
            datapack_label.setText("Non e' possibile generare il datapack, controllare di aver caricato i files e la correttezza del file di configurazione");
        }
    }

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

    private void tryToUpdateMetadataView() {
        //questo metodo serve per aggiornare la view "Impostazione dei metadati" se è stato caricato un nuovo file di config o se la scena è già stata visualizzata
        Navigator.CachedView cachedView = getNav().getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (!(cachedView == null)) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.loadMetadataIntoCards();
        }
    }

    private boolean warningOverride() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Nuovo file");
        alert.setHeaderText("Stai perdendo le modifiche");
        alert.setContentText("Il nuovo file resettera' le modifiche alla configurazione attuale, vuoi continuare?");
        ButtonType continua = new ButtonType("Continua");
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(continua, annulla);
        alert.getDialogPane().lookupButton(annulla).requestFocus();
        return alert.showAndWait().orElse(annulla) == continua;
    }

}
