package cbr_multi.gui.Manager;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.metadata_settings.MetadataSettingsController;
import cbr_multi.gui.roles_settings.FeatureRolesSettingsController;
import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import com.google.gson.Gson;
import com.opencsv.CSVParser;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

import static cbr_multi.gui.cambio_scene.AlertFactory.infoAlert;
import static cbr_multi.gui.cambio_scene.AlertFactory.overrideAlert;
import static cbrlib.caso.loader.CaseLoaderCSV.CSV_SEPARETOR;

/**
 * Si occupa di gestire la validazione ed il salvataggio dei files
 */
public class ConfigManager {


    //utile come bridge per la gui, così posso mostrare i valori del range presenti nel csv ma non nel config
    private final Map<String, Set<String>> missingRangeValuesByMetadata = new HashMap<>();
    public ArrayList<String> errorsClassNames = new ArrayList<>();
    Navigator navigator;
    private File fileCSV;
    private File uploadedFileConfig;
    private File workingFileConfig;
    private PackData packData;
    private boolean isDefaultGenerated = false;
    private boolean dataPackEnabled = false;

    public ConfigManager(Navigator navigator) {
        this.navigator = navigator;
        fillErrorsClassNames();
    }



    /*---------------------------------/
             SALVATAGGIO FILES
    /---------------------------------*/

    public boolean modCurrentFile() {
        try {
            if (uploadedFileConfig == null) return false;
            if (workingFileConfig == null) return false;

            //sull'uploaded file salvo tutti i metadati, anche quelli autogenerati o da ignorare.
            List<MetadataProprieta> metadatiUploaded = getMetadataForUploadedFileSave();
            if (metadatiUploaded == null || metadatiUploaded.isEmpty()) return false;
            List<String> payload = serializeToJson(metadatiUploaded);
            Files.write(uploadedFileConfig.toPath(), payload);

            //sul file working salvo solo i dati "validi" inclusi quelli autogenerati
            List<MetadataProprieta> metadatiWorking = getMetadataForWorkingFileSave();
            if (metadatiWorking == null || metadatiWorking.isEmpty()) return false;
            payload = serializeToJson(metadatiWorking);
            Files.write(workingFileConfig.toPath(), payload);


            infoAlert("Salvataggio Completato!", "Il file e' stato aggiornato", "Percorso:" + uploadedFileConfig.getAbsolutePath());
            checkDatapack();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveOnNewFile() {
        try {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Salva configurazione metadati");
            fc.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("JSON", "*.json")
            );
            fc.setInitialFileName("metadata_config.json");

            File target = fc.showSaveDialog(navigator.getStage());
            if (target == null) return false;

            List<MetadataProprieta> metadatiUploaded = getMetadataForUploadedFileSave();
            if (metadatiUploaded == null || metadatiUploaded.isEmpty()) return false;
            List<String> uploadedPayload = serializeToJson(metadatiUploaded);

            List<MetadataProprieta> metadatiWorking = getMetadataForWorkingFileSave();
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

            checkDatapack();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }



    /*---------------------------------/
                DATA PACK
    /---------------------------------*/

    //CREAZIONE DATAPACK
    public void loadDataPack() {
        try {
            MetadataLoader loaderMT = new MetadataLoaderJson(workingFileConfig);
            CaseLoader loaderCS = new CaseLoaderCSV(fileCSV);
            Loader controllerLoad = new Loader(loaderCS, loaderMT);
            setPackData(controllerLoad.getPackData());

            infoAlert(
                    "Datapack generato",
                    "Il datapack e' stato caricato correttamente",
                    "Feature caricate: " + packData.getNomiFeature().size()
            );

            updateFaturesRolesTable(navigator);
        } catch (Exception e) {
            //dovrebbe essere impossibile finire qua, se ci finiamo vuol dire che qualcosa è sbagliato nella validazione front-end
            e.printStackTrace();
        }
    }

    //qua check che il config file sia corretto sintatticamente
    public void checkDatapack() {

        setDataPackEnabled(false);

        if (!isUsableFile(this.fileCSV) || !isUsableFile(this.workingFileConfig)) return;

        List<MetadataProprieta> metadati = getMetadataForCheck();
        if (metadati == null || metadati.isEmpty()) return;


        //ciclo tutti i metadati, ed al primo che mi da errore blocco e ritorno, non è generabile il datapack
        for (MetadataProprieta metadato : metadati) {
            validateMetadata(metadato);
            ArrayList<String> errori = Logger.getErrLogs();
            if (!errori.isEmpty()) {
                for (String errore : errori) {
                    for (String classe : errorsClassNames) {
                        if (errore.contains(classe)) {
                            return;
                        }
                    }
                }
            }
        }

        //se arriviamo qua non ci sono errori nel logger, il datapack è generabile
        setDataPackEnabled(true);
    }


    //validazione del metadato per riempire il logger
    public void validateMetadata(MetadataProprieta metadataProprieta) {
        //pulizia del logger
        Logger.clearWarnLogs();
        Logger.clearErrLogs();

        //per i campi mancanti del range
        Set<String> missingRangeValues = new HashSet<>();

        try {
            Metadata runtimeMetadata = Metadata.newMetadataFromConfiguration(metadataProprieta);

            //leggo TUTTO il csv
            ArrayList<ArrayList<String>> rows = readAllCsvRows();
            if (rows.isEmpty()) return;

            ArrayList<String> header = rows.get(0);
            //colonna del metadato corrente
            int columnIndex = header.indexOf(metadataProprieta.nome);
            if (columnIndex == -1) return;

            Set<String> allowedValues = new HashSet<>();
            if (metadataProprieta.range != null && !metadataProprieta.range.isBlank()) {
                allowedValues.addAll(Arrays.asList(metadataProprieta.range.split(";")));
            }

            // controllo UI sui valori fuori range (solo informativo per notifica all'utente)
            for (int i = 1; i < rows.size(); i++) {

                ArrayList<String> row = rows.get(i);
                if (columnIndex >= row.size()) continue;

                String value = row.get(columnIndex);
                if (value == null || value.isBlank()) continue;

                if ("composito".equalsIgnoreCase(metadataProprieta.tipo)) {
                    //se il metadato è composito devo splittare i valori del range per capire quali sono mancanti
                    String[] parts = value.split("-");
                    for (String part : parts) {
                        String token = part.trim();
                        if (!allowedValues.contains(token)) {
                            missingRangeValues.add(token);
                        }
                    }
                } else {
                    //se il metadato è stringa o numerico
                    String token = value.trim();
                    if (!allowedValues.contains(token)) {
                        missingRangeValues.add(token);
                    }

                }
            }

            //Validazione reale
            for (int i = 1; i < rows.size(); i++) {

                ArrayList<String> row = rows.get(i);
                if (columnIndex >= row.size()) continue;

                String value = row.get(columnIndex);
                if (value == null || value.isBlank()) continue;
                //qui avviene la vera validazione, quando viene creata la feature, se c'è errore si riempe il logger e si entra nel ramo catch
                runtimeMetadata.newCBRfeature(value);
            }

        } catch (Exception e) {
            //quando si presenta un eccezzione il metadato presenta un errore, non bisogna fare niente, l'errore viene messo nel logger e recuperato successivamente
        } finally {
            //infine recupero i valori mancanti del range (se ce ne sono) così posso notificarli all'utente
            missingRangeValuesByMetadata.put(metadataProprieta.nome, new HashSet<>(missingRangeValues));
        }
    }

    


    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    private ArrayList<ArrayList<String>> readAllCsvRows() {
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

        }

        return rows;
    }

    public void resetConfiguration(Navigator nav) throws IOException {
        setUploadedFileConfig(null);
        deleteWorkingFile();
        setDefaultGenerated(false);
        setDataPackEnabled(false);
        setPackData(null);
        resetModified();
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

    private List<String> serializeToJson(List<MetadataProprieta> list) {
        Gson gson = new Gson();
        List<String> lines = new ArrayList<>(list.size());
        for (MetadataProprieta m : list) {
            lines.add(gson.toJson(m));
        }
        return lines;
    }

    private void fillErrorsClassNames() {

        //tipo Stringa
        errorsClassNames.add("CBRMetaDString");
        errorsClassNames.add("MetadataString");
        //tipo composito
        errorsClassNames.add("CBRMetaDComposit");
        errorsClassNames.add("MetadataComposit");
        //tipo double
        errorsClassNames.add("CBRMetaDDouble");
        errorsClassNames.add("MetadataDouble");
    }

    /*
     * Metodi "Bridge" per il controller della view "Modifica ai metadati"
     */
    private List<MetadataProprieta> getMetadataForUploadedFileSave() {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForSaveUploadedFile();
        } else {
            return null;
        }
    }

    private List<MetadataProprieta> getMetadataForWorkingFileSave() {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForWorkingFile();
        } else {
            return null;
        }
    }

    private List<MetadataProprieta> getMetadataForCheck() {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForCheck();
        } else {
            return null;
        }
    }

    private void resetModified() {
        Navigator.CachedView cachedView = navigator.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.setModified(false);
        }
    }

    /*
     * Metodi "Bridge" per il controller della view "Definizione ruoli delle features"
     */
    private void updateFaturesRolesTable(Navigator nav) {
        Navigator.CachedView cachedView = nav.getCache().get("/ui/features-roles/features-role.fxml");
        if (cachedView != null) {
            FeatureRolesSettingsController featureRolesSettingsController = (FeatureRolesSettingsController) cachedView.getController();
            featureRolesSettingsController.loadTable();
        } else {
            nav.showFeaturesRoles();
            nav.showFiles();
            updateFaturesRolesTable(nav);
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

    public boolean isDataPackEnabled() {
        return dataPackEnabled;
    }

    public void setDataPackEnabled(boolean dataPackEnabled) {
        this.dataPackEnabled = dataPackEnabled;
    }

    public boolean isDefaultGenerated() {
        return isDefaultGenerated;
    }

    public void setDefaultGenerated(boolean defaultGenerated) {
        isDefaultGenerated = defaultGenerated;
    }

    public PackData getPackData() {
        return packData;
    }

    public void setPackData(PackData packData) {
        this.packData = packData;
    }

    public Set<String> getMissingRangeValues(String metadataName) {
        return missingRangeValuesByMetadata.getOrDefault(metadataName, Collections.emptySet());
    }
}