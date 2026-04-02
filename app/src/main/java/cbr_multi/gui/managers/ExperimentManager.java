package cbr_multi.gui.managers;

import cbr_multi.gui.experiment.InferenceModel;
import cbrlib.caso.Case;
import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.utils.Pair;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static cbr_multi.gui.managers.StrategyValidator.*;


public class ExperimentManager {

    //gestione retrival strategy
    private RetrivalStrategy retrivalStrategy;
    private String retrivalStrategyName = "";
    private final HashMap<String, TextField> retrivalParameterFields = new HashMap<>();
    private final AtomicBoolean retrivalParametersSaved = new AtomicBoolean(false);

    //gestione inferenza
    private final ArrayList<InferenceModel> selectedInferences = new ArrayList<>();


    /**
     * @param casoValues Array ordinato dei valori del caso
     * @param packData   il datapack caricato precedentemente
     * @return {@code true} se il check passa, {@code false} altrimenti
     */
    public boolean checkExperiment(String[] casoValues, PackData packData, Label warn_label) {


        String warning = "";
        //check 1 targetFeature sia stata salvata
        String target = getTargetFeature(packData);
        if (target == null) {
            warn_label.setText("Nessun target selezionato");
            return false;
        }

        //check 2 una sola soluzione, ma almeno 1
        warning = checkNumberOfTargets(packData);
        if (warning != null) {
            warn_label.setText(warning);
            return false;
        }
        //check 3 retrival Strategy e parametri
        warning = checkretrival(retrivalStrategy, retrivalParametersSaved);
        if (warning != null) {
            warn_label.setText(warning);
            return false;
        }

        //check 3 inference Stategy e parametri
        boolean atLeastOne = false;
        Metadata targetMetadata = packData.getMetadataByNome(target);
        for (InferenceModel inference : selectedInferences) {
            if (inference.isConsidered()) {
                atLeastOne = true;
                warning = checkInferenceSingle(targetMetadata, inference.getStrategy(), inference.getInferenceParameterSaved());
                if (warning != null) {
                    warn_label.setText(warning);
                    return false;
                }
            }
        }

        if (!atLeastOne) {
            warn_label.setText("Nessuna strategia di inferenza selezionata!");
            return false;
        }


        //check 4 nuovo caso
        warning = checkNewCase(casoValues, packData);
        if (warning != null) {
            warn_label.setText(warning);
            return false;
        }

        return true;
    }


    public String runExperiment(String[] casoValues, PackData packData) {

        String target = getTargetFeature(packData);
        Case newCase = createCaseForExperiment(packData, casoValues);

        //* retrival

        //todo Creare tabella con i casi recuperati
        ArrayList<CaseResult> converted = new ArrayList<>();
        try {
            ArrayList<Pair<Double, Case>> retrivalresult = packData.getRetrivalResult(newCase, retrivalStrategy);
            int i = 1;
            for (Pair<Double, Case> casePair : retrivalresult) {
                System.out.println("caso #" + i++);
            }
            converted = packData.fromCaseToCaseResult(retrivalresult);
        } catch (Exception e) {
            e.printStackTrace();
            return "K deve essere maggiore di 0";
        }



        /*
         * Inferenza
         */
        //todo: l'inferenza va fatta per ogni startegia scelta, e vanno mostrati i risutlati di ogni operazione
        //converto i retrival result perchè il metodo di packdata vuole dei CaseResult


        if (inferenceStrategies instanceof Classification classification) {
            //caso classificazione
            ArrayList<InferenceResult<String>> results = packData.applyClasOps(converted, target,//todo lista algoritmi di classificazione )
            /* serve fare in modo che l'utente possa fare più tipi di inferenza
            //devo ciclare per ogni tipo di inferenza scelta


            ArrayList<InferenceResult<String>> results = packData.ClassificationValue(converted, targetFeature, array-tipiDiInferenze, true)

            // tabella della targetFeature (risultato della previsione)
            for(InferenceResult risultato : results)...{
                            // risultato numerico/stringa che metto nella cella della tabella
                            // la tabella avrà più righe in base al numero di inferenzze scelte
                            // Chiamo entrambi i metodi che recuperano le mappe ciclo for e stampo
                            // Hashtable<String, String> stringResultInfo;
                            // Hashtable<String, Double> numericResultInfo;
            }

            //operatore di vista e omogeneità sono da fare scegliere ( recuperati da classi classificazione o regressione )

            //stampo tutti i casi recuperati dal retrival ( ArrayList<CaseResult> converted )
            //in una tabella
            //in questa tabella per ogni caso recuperato, per ogni sua feature, visualizzo
              la distanza rispetto al caso in input
              operatore di vista calcola omogeneità e colora la tabella

            //creo un altra tabella che ha il caso prototipale
            //operatore di sintesi popola questa tabella
            + valore numerico valori di vista

            getResult() restituisce il valore della targetFeature del caso prototipale
             */


        } else if (inferenceStrategies instanceof Regression regression) {
            //caso regressione
            InferenceResult<Double> result = packData.RegressionValue(converted, getTargetFeature(packData), regression, true);
        } else {
            //ramo in teoria irragiungibile
            return "Tipo inferenza non supportato";
        }

        return null;

    }




    /*---------------------------------/
                  UTILITY
    /---------------------------------*/

    public String getTargetFeature(PackData packData) {
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();
        for (Map.Entry<String, Integer> entry : roles.entrySet()) {
            if (entry.getValue() != null && entry.getValue() == 2) {
                return entry.getKey();
            }
        }
        return null;
    }

    private Case createCaseForExperiment(PackData packData, String[] casoValues) {

        ArrayList<String> nomiFeature = packData.getNomiFeature();
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();

        Case newCase = new Case();

        for (int i = 0; i < nomiFeature.size(); i++) {
            String featureName = nomiFeature.get(i);
            Integer role = roles.get(featureName);
            // aggiungo solo le feature descrizione
            if (role != null && role == 1) {
                newCase.addFeature(featureName, packData.newFeature(featureName, casoValues[i]));
            }
        }

        System.out.println("===== NUOVO CASO =====");
        newCase.printAllFeature(System.out);
        System.out.println("======================");

        return newCase;
    }


    /*---------------------------------/
              Getter e setter
    /---------------------------------*/

    public RetrivalStrategy getRetrivalStrategy() {
        return retrivalStrategy;
    }

    public void setRetrivalStrategy(RetrivalStrategy retrivalStrategy) {
        this.retrivalStrategy = retrivalStrategy;
    }

    public HashMap<String, TextField> getRetrivalParameterFields() {
        return retrivalParameterFields;
    }

    public AtomicBoolean getRetrivalParametersSaved() {
        return retrivalParametersSaved;
    }

    public void setRetrivalParametersSaved(boolean retrivalParametersSaved) {
        this.retrivalParametersSaved.set(retrivalParametersSaved);
    }

    public void setRetrivalStrategyName(String retrivalStrategyName) {
        this.retrivalStrategyName = retrivalStrategyName;
    }

    public String getRetrivalStrategyName() {
        return retrivalStrategyName;
    }


    public ArrayList<InferenceModel> getSelectedInferences() {
        return selectedInferences;
    }

}
