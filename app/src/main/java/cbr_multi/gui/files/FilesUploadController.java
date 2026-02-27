package cbr_multi.gui.files;

import cbr_multi.gui.ControllerGUI;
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
import java.nio.file.Files;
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

    private boolean isDefaultCreated = false;

    @Override
    public void init() {
        updateLabelsAndBtn();
    }

    /**
     * Caricamento del CSV
     */
    public void onNewCSVClick(MouseEvent mouseEvent) {
        File file = fileSelector("csv");
        //caso base non è caricato il file, non cambio la label, return e basta, lo stato non cambia
        if (file == null) return;
        try {
            //mini validazione del csv
            CaseLoaderCSV loader = new CaseLoaderCSV(file);
            loader.readHeaderANDFirstLineData();
            //se la validazione passa allora aggiorno le variabili
            getAppState().getConfigManager().setFileCSV(file);


            //se cambio CSV, invalido la config corrente
            getAppState().getConfigManager().setUploadedFileConfig(null);

            //se avevo un default working, lo elimino
            File wf = getAppState().getConfigManager().getWorkingFileConfig();
            if (wf != null) Files.deleteIfExists(wf.toPath());
            getAppState().getConfigManager().setWorkingFileConfig(null);

            isDefaultCreated = false;

            getAppState().getConfigManager().setDataPackEnabled(false);

            updateLabelsAndBtn();
        } catch (Exception e) {
            //eccezione nel csv, cambio gui e resetto i files
            getAppState().getConfigManager().setFileCSV(null);
            updateLabelsAndBtn();
        }
    }

    /**
     * Caricamento file di configurazione
     */
    public void onNewConfigClick(MouseEvent mouseEvent) throws IOException {
        File file = fileSelector("json");
        if (file == null) return;
        File wf = getAppState().getConfigManager().getWorkingFileConfig();
        if (isDefaultCreated && wf != null) Files.deleteIfExists(wf.toPath());
        try {
            MetadataLoaderJson metaLoader = new MetadataLoaderJson(file);
            metaLoader.loadConfig();
            getAppState().getConfigManager().setUploadedFileConfig(file);

            //creo una copia del file per permettere la modifica
            File workingFile = new File(file.getParent(), "config_working.json");
            Files.copy(file.toPath(), workingFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            getAppState().getConfigManager().setWorkingFileConfig(workingFile);

            getAppState().getConfigManager().checkConfigFile();
            isDefaultCreated = false;
            updateLabelsAndBtn();
        } catch (Exception e) {
            //JSON non valido / non leggibile
            getAppState().getConfigManager().setUploadedFileConfig(null);
            updateLabelsAndBtn();
        }
    }

    /**
     * Generazione File di configurazione di default
     */
    public void onDefaultClicked(MouseEvent mouseEvent) throws IOException {
        try {
            getAppState().getConfigManager().setUploadedFileConfig(null);

            File wf = getAppState().getConfigManager().getWorkingFileConfig();
            if (wf != null) Files.deleteIfExists(wf.toPath());
            getAppState().getConfigManager().setWorkingFileConfig(null);


            CaseLoaderCSV csvLoader = new CaseLoaderCSV(getAppState().getConfigManager().getFileCSV());
            ArrayList<ArrayList<String>> first2Line = csvLoader.readHeaderANDFirstLineData();

            MetadataLoaderJson metaLoader = new MetadataLoaderJson(null);
            try {
                metaLoader.checkHeader(first2Line);
            } catch (IllegalArgumentException ignored) {
                // è normale viene lanciata dopo la generazione del default
            }

            File defaultFile = new File("default.json");
            System.out.println("default.json atteso in: " + defaultFile.getAbsolutePath());
            System.out.println("Esiste? " + defaultFile.exists());

            getAppState().getConfigManager().setWorkingFileConfig(defaultFile);

            isDefaultCreated = true;

            updateLabelsAndBtn();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Aggionra la gui in base allo stato dei files caricati
     */
    public void updateLabelsAndBtn() {
        File csvFile = getAppState().getConfigManager().getFileCSV();
        File confiogFile = getAppState().getConfigManager().getUploadedFileConfig();
        if (csvFile == null) {
            csv_label.setText("Selezionare CSV da caricare");
            default_conf_btn.setDisable(true);
            default_conf_label.setText("Carica prima il CSV");
        } else {
            csv_label.setText(csvFile.getAbsolutePath());
            if (isDefaultCreated) {
                default_conf_btn.setDisable(true);
                default_conf_label.setText("File gia' creato");
            } else {
                default_conf_btn.setDisable(false);
                default_conf_label.setText("E' possibile generare una configurazione di default. Attenzione, questa azione rimuovera' il file di configurazione se presente");
            }
        }
        if (confiogFile == null) {
            if (isDefaultCreated) {
                config_label.setText("Selezionare file di configurazione da caricare (Questo eliminerà il file di default!!)");
            } else {
                config_label.setText("Selezionare file di configurazione da caricare");
            }
        } else {
            config_label.setText(confiogFile.getAbsolutePath());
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


}
