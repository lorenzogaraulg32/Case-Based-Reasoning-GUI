package cbr_multi.gui.managers;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.utility.ControllerBridge;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.loader.MetadataLoaderJson;
import com.google.gson.Gson;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static cbr_multi.gui.utility.AlertFactory.infoAlert;
import static cbr_multi.gui.utility.AlertFactory.overrideAlert;
import static cbrlib.caso.loader.CaseLoaderCSV.CSV_SEPARETOR;

/**
 * Si occupa di gestire i files nel sistema
 */
public class FileManager implements ControllerBridge {

    //file csv caricato dall'utente
    private File fileCSV;
    private ArrayList<ArrayList<String>> CSVRows = new ArrayList<ArrayList<String>>();


    //file di configurazione caricato dall'utente
    private File uploadedFileConfig;

    //copia del file di config caricato dall'utente per operazioni
    private File workingFileConfig;

    //true se il file di default è generato, false altrimenti
    private boolean isDefaultGenerated = false;



    /*---------------------------------/
             SALVATAGGIO FILES
    /---------------------------------*/

    public boolean modCurrentFile(Navigator navigator) {
        try {
            if (uploadedFileConfig == null) return false;
            if (workingFileConfig == null) return false;

            //sull'uploaded file salvo tutti i metadati, anche quelli autogenerati o da ignorare.
            List<MetadataProprieta> metadatiUploaded = getMetadataForUploadedFileSave(navigator);
            if (metadatiUploaded == null || metadatiUploaded.isEmpty()) return false;
            List<String> payload = serializeToJson(metadatiUploaded);
            Files.write(uploadedFileConfig.toPath(), payload);

            //sul file working salvo solo i dati "validi" inclusi quelli autogenerati
            List<MetadataProprieta> metadatiWorking = getMetadataForWorkingFileSave(navigator);
            if (metadatiWorking == null || metadatiWorking.isEmpty()) return false;
            payload = serializeToJson(metadatiWorking);
            Files.write(workingFileConfig.toPath(), payload);


            infoAlert("Salvataggio Completato!",
                    "Il file e' stato aggiornato",
                    "Percorso:" + uploadedFileConfig.getAbsolutePath()
            );
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveOnNewFile(Navigator navigator) {
        try {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Salva configurazione metadati");
            fc.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("JSON", "*.json")
            );
            fc.setInitialFileName("metadata_config.json");

            File target = fc.showSaveDialog(navigator.getStage());
            if (target == null) return false;

            List<MetadataProprieta> metadatiUploaded = getMetadataForUploadedFileSave(navigator);
            if (metadatiUploaded == null || metadatiUploaded.isEmpty()) return false;
            List<String> uploadedPayload = serializeToJson(metadatiUploaded);

            List<MetadataProprieta> metadatiWorking = getMetadataForWorkingFileSave(navigator);
            if (metadatiWorking == null || metadatiWorking.isEmpty()) return false;
            List<String> workingPayload = serializeToJson(metadatiWorking);

            Files.write(target.toPath(), uploadedPayload);

            uploadedFileConfig = target;

            if (workingFileConfig != null) {
                Files.deleteIfExists(workingFileConfig.toPath());
            }

            //non chiamo il metodo generateWorkingFile() perchè non voglio una copia dell'uploaded, ma visualizzare solo i metadati corretti!
            workingFileConfig = File.createTempFile("config_working", ".json");
            workingFileConfig.deleteOnExit();
            Files.write(workingFileConfig.toPath(), workingPayload);


            if (isDefaultGenerated()) {
                setDefaultGenerated(false);
            }

            infoAlert(
                    "Salvataggio Completato!",
                    "Il file e' stato salvato",
                    "Percorso: " + target.getAbsolutePath()
            );
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }




    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    public ArrayList<ArrayList<String>> readAllCsvRows() {
        ArrayList<ArrayList<String>> rows = new ArrayList<>();
        try {
            Reader reader = new BufferedReader(new FileReader(getFileCSV()));
            CSVParser parser = new CSVParserBuilder()
                    .withSeparator(CSV_SEPARETOR)
                    .withIgnoreQuotations(true)
                    .build();

            CSVReader csvReader = new CSVReaderBuilder(reader)
                    .withCSVParser(parser)
                    .build();

            String[] line;
            while ((line = csvReader.readNext()) != null) {
                rows.add(new ArrayList<>(Arrays.asList(line)));
            }
            csvReader.close();

        } catch (Exception ignored) {
            ignored.printStackTrace();
        }

        return rows;
    }

    private List<String> serializeToJson(List<MetadataProprieta> list) {
        Gson gson = new Gson();
        List<String> lines = new ArrayList<>(list.size());
        for (MetadataProprieta m : list) {
            lines.add(gson.toJson(m));
        }
        return lines;
    }

    public void deleteWorkingFile() throws IOException {
        if (getWorkingFileConfig() != null) {
            Files.deleteIfExists(getWorkingFileConfig().toPath());
        }
        setWorkingFileConfig(null);
    }

    public void generateWorkingFile(File file) throws IOException {

        File workingFile = File.createTempFile("config_working_", ".json");

        Files.copy(
                file.toPath(),
                workingFile.toPath(),
                StandardCopyOption.REPLACE_EXISTING
        );

        workingFile.deleteOnExit();

        setWorkingFileConfig(workingFile);
    }

    public void generateDefaultConfig() throws IOException {
        //Generazione del file di default
        CaseLoaderCSV csvLoader = new CaseLoaderCSV(getFileCSV());
        ArrayList<ArrayList<String>> first2Line = csvLoader.readHeaderANDFirstLineData();
        MetadataLoaderJson metaLoader = new MetadataLoaderJson(null);
        try {
            metaLoader.checkHeader(first2Line);
        } catch (IllegalArgumentException | IOException ignored) {
            // è normale viene lanciata dopo la generazione del default
        }
        File defaultFile = File.createTempFile("config_default_", ".json");
        defaultFile.deleteOnExit();
        setWorkingFileConfig(defaultFile);
        setDefaultGenerated(true);
    }

    public boolean isUsableFile(File file) {
        return file != null && file.exists() && file.length() > 0;
    }

    public boolean canLoadNewCsv(File newFile) throws IOException {

        if (fileCSV == null) return true;
        if (Files.mismatch(fileCSV.toPath(), newFile.toPath()) == -1) {
            return false;
        }
        return overrideAlert();
    }

    public boolean canOverrideConfig() {
        if (uploadedFileConfig != null || isDefaultGenerated()) {
            return overrideAlert();
        }
        return true;
    }

    /**
     * Chiamato 1 sola volta quando viene caricato il CSV
     * Legge il CSV e lo salva im memoria, se vuoto lancia eccezione
     */
    public void readAllCSV() throws Exception {
        this.CSVRows.clear();
        ArrayList<ArrayList<String>> rows = readAllCsvRows();
        if (rows.isEmpty()) {
            throw new Exception("Nessuna riga del csv è stata letta");
        } else {
            this.CSVRows = rows;
        }
    }

    /*---------------------------------/
              Getter e setter
    /---------------------------------*/


    public File getFileCSV() {
        return fileCSV;
    }

    public void setFileCSV(File fileCSV) {
        this.fileCSV = fileCSV;
    }

    public File getUploadedFileConfig() {
        return uploadedFileConfig;
    }

    public void setUploadedFileConfig(File uploadedFileConfig) {
        this.uploadedFileConfig = uploadedFileConfig;
    }

    public File getWorkingFileConfig() {
        return workingFileConfig;
    }

    public void setWorkingFileConfig(File workingFileConfig) {
        this.workingFileConfig = workingFileConfig;
    }

    public boolean isDefaultGenerated() {
        return isDefaultGenerated;
    }

    public void setDefaultGenerated(boolean defaultGenerated) {
        isDefaultGenerated = defaultGenerated;
    }

    public ArrayList<ArrayList<String>> getCSVRows() {
        return CSVRows;
    }

    public void setCSVRows(ArrayList<ArrayList<String>> CSVRows) {
        this.CSVRows = CSVRows;
    }
}
