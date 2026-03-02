package cbr_multi.gui.appState;

import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.loader.MetadataLoaderJson;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.LinkedHashSet;
import java.util.Set;

public class ConfigManager {

    private File fileCSV;

    private File uploadedFileConfig;
    private File workingFileConfig;

    private Set<String> configKeys;
    private Set<String> missing;
    private Set<String> extra;

    private boolean dataPackEnabled = false;

    /* todo: questa classe si occupa di gestire e validare il file di configurazione prima di generare il datapack.
     *
     *
     */
    public ConfigManager() {

    }

    /**
     * Verifica se può essere creato il dataPack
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

        setConfigKeys(configKeys);
        setExtra(extra);
        setMissing(missing);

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

    public Set<String> getConfigKeys() {
        return configKeys;
    }

    public void setConfigKeys(Set<String> configKeys) {
        this.configKeys = configKeys;
    }

    public Set<String> getMissing() {
        return missing;
    }

    public void setMissing(Set<String> missing) {
        this.missing = missing;
    }

    public Set<String> getExtra() {
        return extra;
    }

    public void setExtra(Set<String> extra) {
        this.extra = extra;
    }


}
