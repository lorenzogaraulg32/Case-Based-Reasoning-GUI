package cbr_multi.gui.appState;

import cbr_multi.gui.cambio_scene.Navigator;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.loader.MetadataLoaderJson;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;

public class ConfigManager {

    private File fileCSV;

    private File uploadedFileConfig;
    private File workingFileConfig;

    private boolean isDefaultGenerated = false;
    private boolean dataPackEnabled = false;

    /* todo: questa classe si occupa di gestire il file di configurazione e di generare il datapack.
     *
     *
     */
    public ConfigManager() {

    }


    /*
     *  Salvataggio Files
     */
    public void modCurrentFile(List<MetadataProprieta> list, Navigator nav) {
        try {
            //modifico entrambi i files
            if (uploadedFileConfig == null) return;
            if (workingFileConfig == null) return;

            List<String> payload = serializeToJson(list);
            Files.write(workingFileConfig.toPath(), payload);
            Files.write(uploadedFileConfig.toPath(), payload);
            nav.infoAlert("Salvataggio Completato!", "Il file e' stato aggiornato", "Percorso:" + uploadedFileConfig.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveOnNewFile(List<MetadataProprieta> list, Navigator nav) {
        try {
            javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
            fc.setTitle("Salva configurazione metadati");
            fc.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("JSON", "*.json")
            );
            fc.setInitialFileName("metadata_config.json");

            File target = fc.showSaveDialog(nav.getStage());
            if (target == null) return; //annullamento

            Files.write(target.toPath(), serializeToJson(list));

            //elimino il vecchio working file
            if (workingFileConfig != null) Files.deleteIfExists(workingFileConfig.toPath());

            //update del nuovo file caricato (quello appena salvato)
            uploadedFileConfig = target;

            //update del working file (copia di quello appena salvato)
            workingFileConfig = new File(target.getParent(), "config_working.json");
            Files.copy(target.toPath(), workingFileConfig.toPath(), StandardCopyOption.REPLACE_EXISTING);

            nav.infoAlert("Salvataggio Completato!", "Il file e' stato salvato", "Percorso:" + target.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * @return Metadati formato json
     */
    private List<String> serializeToJson(List<MetadataProprieta> list) {
        Gson gson = new Gson();
        List<String> lines = new ArrayList<>(list.size());
        for (MetadataProprieta m : list) {
            lines.add(gson.toJson(m));
        }
        return lines;
    }


    /**
     * todo: MODIFICARE COMPLETAMENTE QUESTO METODO
     *
     * @throws IOException
     */
    public void checkWorkingConfigFile() throws IOException {

        // Recupero la config nonostante eventuali errori/warning
        MetadataLoaderJson metaLoader = new MetadataLoaderJson(this.workingFileConfig);
        Hashtable<String, Metadata> config = metaLoader.getConfigUnsafe();

        // recupero header del csv
        CaseLoaderCSV csvLoader = new CaseLoaderCSV(getFileCSV());
        ArrayList<ArrayList<String>> data = csvLoader.readHeaderANDFirstLineData();
        ArrayList<String> header = data.get(0); // prima riga = header

        //calcolo le colonne del CSV file
        Set<String> csvCols = new LinkedHashSet<>(header);
        Set<String> configKeys = new LinkedHashSet<>(config.keySet());

        Set<String> missing = new LinkedHashSet<>(csvCols);
        missing.removeAll(configKeys);

        Set<String> extra = new LinkedHashSet<>(configKeys);
        extra.removeAll(csvCols);

        if (!missing.isEmpty() || !extra.isEmpty()) {
            dataPackEnabled = false;
            return;
        }

        dataPackEnabled = true;
    }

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
}
