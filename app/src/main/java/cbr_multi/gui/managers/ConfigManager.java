package cbr_multi.gui.managers;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.utility.ControllerBridge;
import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;

import java.util.*;

import static cbr_multi.gui.utility.AlertFactory.infoAlert;

/**
 * Si occupa di gestire la validazione ed il salvataggio dei files
 */
public class ConfigManager implements ControllerBridge {

    //utile come bridge per la gui, così posso mostrare i valori del range presenti nel csv ma non nel config
    private final Map<String, Set<String>> missingRangeValuesByMetadata = new HashMap<>();

    public ArrayList<String> errorsClassNames = new ArrayList<>();

    private PackData packData;

    private boolean dataPackEnabled = false;

    public ConfigManager() {
        fillErrorsClassNames();
    }




    /*---------------------------------/
                DATA PACK
    /---------------------------------*/

    //CREAZIONE DATAPACK
    public void loadDataPack(FileManager fileManager, Navigator navigator) {
        try {
            MetadataLoader loaderMT = new MetadataLoaderJson(fileManager.getWorkingFileConfig());
            CaseLoader loaderCS = new CaseLoaderCSV(fileManager.getFileCSV());
            Loader controllerLoad = new Loader(loaderCS, loaderMT);
            setPackData(controllerLoad.getPackData());

            infoAlert(
                    "Datapack generato",
                    "Il datapack e' stato caricato correttamente",
                    "Feature caricate: " + packData.getNomiFeature().size()
            );
            updateFeaturesRolesTable(navigator);
            updateExperimentNewCaseTable(navigator);
        } catch (Exception e) {
            //dovrebbe essere impossibile finire qua, se ci finiamo vuol dire che qualcosa è sbagliato nella validazione front-end
            e.printStackTrace();
            infoAlert("Failure", "Generazione datapack fallita", "La generazione del datapack non è andata a buon fine");
        }
    }

    //qua check che il config file sia corretto sintatticamente
    public void checkDatapack(FileManager fileManager, Navigator navigator) {
        setDataPackEnabled(false);
        if (!fileManager.isUsableFile(fileManager.getFileCSV()) || !fileManager.isUsableFile(fileManager.getWorkingFileConfig())) {
            return;
        }

        List<MetadataProprieta> metadati = getMetadataForCheck(navigator);

        if (metadati == null || metadati.isEmpty()) {
            return;
        }

        //ciclo tutti i metadati, ed al primo che mi da errore blocco e ritorno, non è generabile il datapack
        for (MetadataProprieta metadato : metadati) {
            validateMetadata(metadato, fileManager);
            ArrayList<String> errori = Logger.getErrLogs();
            if (!errori.isEmpty()) {
                for (String errore : errori) {
                    for (String classe : errorsClassNames) {
                        if (errore.contains(classe)) {
                            System.out.println("Errore metadati: " + errore);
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
    public void validateMetadata(MetadataProprieta metadataProprieta, FileManager fileManager) {
        //pulizia del logger
        Logger.clearWarnLogs();
        Logger.clearErrLogs();

        //per i campi mancanti del range
        Set<String> missingRangeValues = new HashSet<>();

        try {
            Metadata runtimeMetadata = Metadata.newMetadataFromConfiguration(metadataProprieta);

            ArrayList<ArrayList<String>> CSVRows = fileManager.getCSVRows();
            ArrayList<String> header = CSVRows.get(0);
            //colonna del metadato corrente
            int columnIndex = header.indexOf(metadataProprieta.nome);

            Set<String> allowedValues = new HashSet<>();

            if (metadataProprieta.range != null && !metadataProprieta.range.isBlank()) {
                allowedValues.addAll(Arrays.asList(metadataProprieta.range.split(";")));
            }



            // controllo UI sui valori fuori range (solo informativo per notifica all'utente)
            for (int i = 1; i < CSVRows.size(); i++) {

                ArrayList<String> row = CSVRows.get(i);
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

            if (columnIndex < 0) {
                return;
            }
            //Validazione reale
            for (int i = 1; i < CSVRows.size(); i++) {

                ArrayList<String> row = CSVRows.get(i);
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

    public boolean isDataPackEnabled() {
        return dataPackEnabled;
    }

    public void setDataPackEnabled(boolean dataPackEnabled) {
        this.dataPackEnabled = dataPackEnabled;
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