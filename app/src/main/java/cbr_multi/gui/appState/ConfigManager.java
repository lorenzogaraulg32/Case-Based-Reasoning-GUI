package cbr_multi.gui.appState;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.metadata_settings.MetadataSettingsController;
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

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import static cbr_multi.gui.cambio_scene.AlertCollection.infoAlert;
import static cbr_multi.gui.cambio_scene.AlertCollection.warningOverride;

/**
 * Si occupa di gestire la validazione ed il salvataggio dei files
 */
public class ConfigManager {


    private File fileCSV;
    private File uploadedFileConfig;
    private File workingFileConfig;

    private PackData packData;

    private boolean isDefaultGenerated = false;
    private boolean dataPackEnabled = false;

    public ArrayList<String> errorsClassNames = new ArrayList<>();


    public ConfigManager() {
        fillErrorsClassNames();
    }



    /*---------------------------------/
             SALVATAGGIO FILES
    /---------------------------------*/

    public boolean modCurrentFile(Navigator nav) {
        try {
            if (uploadedFileConfig == null) return false;
            if (workingFileConfig == null) return false;

            //sull'uploaded file salvo tutti i metadati, anche quelli autogenerati o da ignorare.
            List<MetadataProprieta> metadatiUploaded = getMetadataForUploadedFileSave(nav);
            if (metadatiUploaded == null || metadatiUploaded.isEmpty()) return false;
            List<String> payload = serializeToJson(metadatiUploaded);
            Files.write(uploadedFileConfig.toPath(), payload);

            //sul file working salvo solo i dati "validi" inclusi quelli autogenerati
            List<MetadataProprieta> metadatiWorking = getMetadataForWorkingFileSave(nav);
            if (metadatiWorking == null || metadatiWorking.isEmpty()) return false;
            payload = serializeToJson(metadatiWorking);
            Files.write(workingFileConfig.toPath(), payload);


            infoAlert("Salvataggio Completato!", "Il file e' stato aggiornato", "Percorso:" + uploadedFileConfig.getAbsolutePath());
            checkDatapack(nav);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveOnNewFile(Navigator nav) {
        try {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Salva configurazione metadati");
            fc.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("JSON", "*.json")
            );
            fc.setInitialFileName("metadata_config.json");

            File target = fc.showSaveDialog(nav.getStage());
            if (target == null) return false;

            List<MetadataProprieta> metadatiUploaded = getMetadataForUploadedFileSave(nav);
            if (metadatiUploaded == null || metadatiUploaded.isEmpty()) return false;
            List<String> uploadedPayload = serializeToJson(metadatiUploaded);

            List<MetadataProprieta> metadatiWorking = getMetadataForWorkingFileSave(nav);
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

            checkDatapack(nav);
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

            System.out.println("Datapack generato correttamente");
            System.out.println("Feature: " + packData.getNomiFeature());
            System.out.println("Usage: " + packData.getAllFeaturesUsage());

            System.out.println(this.packData);
        } catch (Exception e) {
            //dovrebbe essere impossibile finire qua, se ci finiamo vuol dire che qualcosa è sbagliato nella validazione front-end
            e.printStackTrace();
        }
    }

    //qua check che il config file sia corretto sintatticamente
    public void checkDatapack(Navigator nav) {

        setDataPackEnabled(false);

        if (!isUsableFile(this.fileCSV) || !isUsableFile(this.workingFileConfig)) return;

        List<MetadataProprieta> metadati = getMetadataForCheck(nav);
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


        //se arriviamo qua non ci sono errori nel logger
        setDataPackEnabled(true);
    }


    //validazione del metadato per riempire il logger
    public void validateMetadata(MetadataProprieta metadataProprieta) {
        //se non è nel csv non ha bisogno di validazione
        //se è autogenerato sicuramente il datapack non è generabile, notifica all'utente di salvare prima il file
        Logger.clearWarnLogs();
        Logger.clearErrLogs();
        try {
            // costruzione metadata runtime
            Metadata runtimeMetadata = Metadata.newMetadataFromConfiguration(metadataProprieta);

            // lettura csv
            CaseLoaderCSV loader = new CaseLoaderCSV(getFileCSV());
            ArrayList<ArrayList<String>> rows = loader.readHeaderANDFirstLineData();

            ArrayList<String> header = rows.get(0);
            int columnIndex = header.indexOf(metadataProprieta.nome);

            if (columnIndex == -1) {
                return;
            }

            for (int i = 1; i < rows.size(); i++) {
                ArrayList<String> row = rows.get(i);
                if (columnIndex >= row.size()) {
                    continue;
                }

                String value = row.get(columnIndex);
                //qui avviene la vera validaizone, quando viene creata la feature
                runtimeMetadata.newCBRfeature(value);
            }

        } catch (Exception e) {
            //non fare niente
        }
    }

    


    /*---------------------------------/
                 UTILITY
    /---------------------------------*/

    public void clearConfigState(Navigator nav) throws IOException {
        setUploadedFileConfig(null);
        deleteWorkingFile();
        setDefaultGenerated(false);
        resetModified(nav);
        setDataPackEnabled(false);
        setPackData(null);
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
        return warningOverride();
    }

    public boolean canOverrideConfig() {
        if (uploadedFileConfig != null || isDefaultGenerated()) {
            return warningOverride();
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

    private List<MetadataProprieta> getMetadataForUploadedFileSave(Navigator nav) {
        Navigator.CachedView cachedView = nav.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForSaveUploadedFile();
        } else {
            return null;
        }
    }

    private List<MetadataProprieta> getMetadataForWorkingFileSave(Navigator nav) {
        Navigator.CachedView cachedView = nav.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForWorkingFile();
        } else {
            return null;
        }
    }

    private List<MetadataProprieta> getMetadataForCheck(Navigator nav) {
        Navigator.CachedView cachedView = nav.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            return metadataSettingsController.collectMetadataFromCardsForCheck();
        } else {
            return null;
        }
    }

    private void resetModified(Navigator nav) {
        Navigator.CachedView cachedView = nav.getCache().get("/ui/metadata-settings/metadata-settings.fxml");
        if (cachedView != null) {
            MetadataSettingsController metadataSettingsController = (MetadataSettingsController) cachedView.getController();
            metadataSettingsController.setModified(false);
        }
    }

    //utili per il parsing del logger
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
}