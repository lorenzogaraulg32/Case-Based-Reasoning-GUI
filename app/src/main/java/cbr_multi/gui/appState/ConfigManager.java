package cbr_multi.gui.appState;

import cbr_multi.gui.cambio_scene.Navigator;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.SupportedFeature;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import com.google.gson.Gson;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class ConfigManager {


    private Map<String, Class<?>> tipiConsentiti = LoaderPluginable.getComponents(PluginableType.MetadataType.label);
    private Map<String, Class<?>> distanceConsentiti = LoaderPluginable.getComponents(PluginableType.FeatureDistanceFunction.label);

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


    /*
     * Check campi della config
     */

    /**
     * Verifica se tipo e funzione di distanza sono compatibili.
     *
     * @param tipo     tipo del metadato
     * @param distFunc funzione di distanza
     * @return {@code true} se compatibili, {@code false} altrimenti
     */
    public boolean isDistanceCompatible(String tipo, String distFunc) {
        if (tipo == null || distFunc == null) return false;
        //se default è per forza compatibile
        if ("default".equalsIgnoreCase(distFunc)) return true;

        //recupero la classe che rappresenta tipo e funzione di distanza correnti
        Class<?> tipoClass = tipiConsentiti.get(tipo);
        Class<?> distanceClass = distanceConsentiti.get(distFunc);
        if (tipoClass == null || distanceClass == null) return false;

        //recupero le annotazioni della classe
        CommonName tipoAnnotation = tipoClass.getAnnotation(CommonName.class);
        SupportedFeature supportedTypes = distanceClass.getAnnotation(SupportedFeature.class);

        if (tipoAnnotation == null || supportedTypes == null) return false;

        //controllo se nei tipi supportati dalla funzione c'è il tipo selezionato
        String metaName = tipoAnnotation.name();
        for (String s : supportedTypes.value()) {
            if (metaName.equalsIgnoreCase(s)) return true;
        }
        return false;
    }

    /**
     * Validazione del range di un metadato
     *
     * @param tipo  tipo del metadato
     * @param range range del metadato
     * @return {@code null} se compatibili, messaggio di errore altirmenti
     */
    public String isRangeCompatible(String tipo, String range) {
        // dovrebbe essere impossibile questo caso, messo solo per sicurezza
        if (tipo == null) return "Tipo non selezionato";

        if (range == null || range.isBlank() || range.equals("unset")) return "Range non impostato";

        // recupero i valori del range
        String[] raw = range.split(";");
        List<String> parts = new ArrayList<>();
        for (String p : raw) {
            String t = p.trim();
            if (t.isEmpty()) return "Range non valido: valori vuoti (es. 'a;;b' o ';a').";
            parts.add(t);
        }

        String t = tipo.trim().toLowerCase();

        switch (t) {
            case "numero" -> {
                //atteso min;max
                if (parts.size() <= 2) return "Formato richiesto : min;max";
                Double min = parseDouble(parts.get(0));
                Double max = parseDouble(parts.get(1));
                if (min == null || max == null) return "Formato richiesto : min;max, con due numeri (es. '0;100')";
                if (min > max) return "Formato richiesto : min;max, il minimo non può superare il massimo";
                return null;
            }
            case "stringa", "composito" -> {
                //atteso val1;val2;val3;...
                if (parts.size() < 1) return "Formato richiesto : val1;val2;val3, è necessario almeno un valore";
                if (new HashSet<>(parts).size() != parts.size())
                    return "Formato richiesto : val1;val2;val3, senza duplicati";
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    //utility per il check del range
    private Double parseDouble(String s) {
        try {
            return Double.parseDouble(s.replace(",", "."));
        } catch (Exception e) {
            return null;
        }
    }


    /*
     * Getter e setter
     */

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

    public Map<String, Class<?>> getTipiConsentiti() {
        return tipiConsentiti;
    }


    public Map<String, Class<?>> getDistanceConsentiti() {
        return distanceConsentiti;
    }


}