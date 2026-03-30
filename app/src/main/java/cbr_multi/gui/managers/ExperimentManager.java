package cbr_multi.gui.managers;

import cbrlib.caso.Case;
import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.utils.Pair;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;


public class ExperimentManager {

    //gestione retrival strategy
    private RetrivalStrategy retrivalStrategy;
    private String retrivalStrategyName = "";
    private final HashMap<String, TextField> retrivalParameterFields = new HashMap<>();
    private final AtomicBoolean retrivalParametersSaved = new AtomicBoolean(false);

    //gestione inferenza
    private InferenceBase inferenceStrategy;
    private String inferenceStrategyName = "";
    private final HashMap<String, TextField> inferenceParameterFields = new HashMap<>();
    private final AtomicBoolean inferenceParametersSaved = new AtomicBoolean(false);

    boolean canRunExperiment = false;
    boolean isSolutionSelected = false;


    private boolean checkTarget = false;
    private boolean checkRetrival = false;
    private boolean checkInference = false;

    /**
     * @param casoValues Array ordinato dei valori del caso
     * @param packData   il datapck caricato precedentemente
     * @return {@code null} se il check passa, stringa di errore altrimenti
     */
    public String checkExperiment(String[] casoValues, PackData packData) {

        this.canRunExperiment = false;

        //check 1 -> deve essere stata scelta una feature soluzione
        String checkTarget = checkTarget(packData);
        if (checkTarget != null) {
            return checkTarget;
        }
        //check 2 -> deve essere stata scelta la strategia di recupero
        String checkRetrival = checkretrival();
        if (checkRetrival != null) {
            return checkRetrival;
        }
        //check 3 -> deve essere stato scelto il tipo di inferenza
        String checkInference = checkInference(packData);
        if (checkInference != null) {
            return checkInference;
        }
        //check 4 -> il nuovo caso deve essere corretto
        String checkNuovoCaso = checkNewCase(casoValues, packData);
        if (checkNuovoCaso != null) {
            return checkNuovoCaso;
        }

        //se arriviamo fin qua tutti i check sono passati possiamo eseguire l'esperimento
        canRunExperiment = true;
        return null;
    }

    //per essere corretto deve esserci almeno ed un solo target. Potenzialmente da apostare qua il check se il target è compatibile con il tipo di inferenza
    public String checkTarget(PackData packData) {
        checkTarget = false;
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();
        int countSolution = 0;
        for (Map.Entry<String, Integer> entry : roles.entrySet()) {
            if (entry.getValue() == 2) {
                countSolution++;
            }
        }

        if (countSolution == 0) {
            return "Non e' stata scelta alcuna feature soluzione";
        }

        if (countSolution > 1) {
            return "Errore: piu' feature soluzione selezionate";
        }
        checkTarget = true;
        return null;
    }

    //basta che la retrival strategy sia selezionata e salvata, validazione frontend avviene nel controller
    public String checkretrival() {
        checkRetrival = false;
        if (retrivalStrategy == null) {
            return "Nessuna strategia di recupero selezionata";
        }

        if (!retrivalParametersSaved.get()) {
            return "Valori strategia di recupero non salvati";
        }
        checkRetrival = true;
        return null;
    }

    //basta che l'innferenza sia selezionata e salvata, validazione frontend nel controller
    public String checkInference(PackData packData) {
        checkInference = false;
        String targetFeatureName = getTargetFeature(packData);
        Metadata targetFeatureMetadata = packData.getMetadataByNome(targetFeatureName);
        String tipo = targetFeatureMetadata.getTipo();

        if (inferenceStrategy == null) {
            return "Nessuna strategia di inferenza selezionata";
        }

        if (!inferenceParametersSaved.get()) {
            return "Valori strategia di inferenza non salvati";
        }

        boolean isCategorical = tipo.equalsIgnoreCase("stringa") || tipo.equalsIgnoreCase("composito");
        if (inferenceStrategy instanceof Classification && !isCategorical) {
            return "Il tipo \"" + tipo + "\" non e'compatibile con la Classificazione";
        }

        boolean isNumeric = tipo.equalsIgnoreCase("numero");
        if (inferenceStrategy instanceof Regression && !isNumeric) {
            return "Il tipo \"" + tipo + "\" non e'compatibile con la Regressione";
        }
        checkInference = true;
        return null;
    }

    /*
     * Il nuovo caso deve:
     * 1) non essere null
     * 2) le feature che sono descrizione devono avere dei valori validi ( in teoria controllato anche nella card, ma non di tutti i campi, vedi todo)
     * Potenzialmente tramite la catch dovrei poter recuperare gli errori specifici, ma meglio validazione front end per evitare eventuale parsing
     */
    private String checkNewCase(String[] casoValues, PackData packData) {
        if (casoValues == null || casoValues.length == 0) {
            return "Nuovo caso vuoto";
        }
        ArrayList<String> nomiFeature = packData.getNomiFeature();
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();

        try {
            for (int i = 0; i < nomiFeature.size(); i++) {


                String featureName = nomiFeature.get(i);
                Integer role = roles.get(featureName);
                Metadata metadata = packData.getMetadataByNome(featureName);

                // valido solo le feature descrizione
                if (role == null || role != 1) {
                    continue;
                }

                String value = casoValues[i];

                if ((value == null || value.isBlank()) && !metadata.opzionale()) {
                    return "Valore nullo o vuoto per la feature: " + featureName;
                }
                packData.newFeature(featureName, value);
            }

            return null;

        } catch (Exception e) {
            return "Valori nuovo caso incorretti";
        }
    }

    /*
     * Questo metodo dovrebbe riuscire a far partire l'esperimento con un nuovo caso, se tutto è corretto.
     * Devo trovare un modo di mostrare la correlazione tramite il controller, quindi potenzialmente questo metodo potrebbe ritornare la mappa che ricevo
     * quando tento di recuperare la correlazione tramite "InferenceResult"
     * Quindi showCorrelationResult va spostato nel controller, e questo metodo devo ritornare la mappa
     * (sempre se è come penso io)
     */
    public void runExperiment(String[] casoValues, PackData packData) {
        if (!canRunExperiment) {
            System.out.println("ExperimentManager | Errore in runExperiment() sconosciuto");
            return;
        }
        //controllo ridondante, non dovrebbe mai essere null se siamo qua!
        String targetFeature = getTargetFeature(packData);
        if (targetFeature == null) {
            System.out.println("ERRORE NESSUNA FEATURE TARGET SELEZIONATA");
            return;
        }
        ArrayList<String> nomiFeature = packData.getNomiFeature();
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();

        /*
         * Costruzione nuovo caso
         */

        /*Usato come test:
         *   age = 25
         *   height = 181
         *   weight = 73
         *   team = Bologna
         *   experience_years = 4
         *   preferred_foot = right
         *   skills = passing-dribbling-vision
         *   injury_history = none
         *   speed = 7.4
         *   stamina = 8.3
         *   strength = 7.0
         *   nationality = Italy
         *   contract_years = 4
         *   market_value = 14.6
         *   traits = balanced-creative
         *   passing_accuracy = 84
         *   goals_last_season = 7
         *   assists_last_season = 8
         *   training_focus = passing-control
         *
         * Tagert Position, expected result = Midfielder
         */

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

        /*
         * Retrival
         */
        int i = 1;
        System.out.println("===== CASI RECUPERATI =====");
        ArrayList<Pair<Double, Case>> retrivalresult = packData.getRetrivalResult(newCase, retrivalStrategy);
        for (Pair<Double, Case> p : retrivalresult) {
            System.out.println("caso #" + i++);
            System.out.println("Distanza: " + p.Left);
            System.out.println("Caso: ");
            p.Right.printAllFeature(System.out);
            System.out.println("======================");
        }


        /*
         * Inferenza
         */

        //converto i retrival result perchè il metodo di packdata vuole dei CaseResult
        ArrayList<CaseResult> converted = packData.fromCaseToCaseResult(retrivalresult);

        System.out.println("===== RISULTATO INFERENZA =====");
        System.out.println("Target: " + targetFeature);

        //potrebbe essere necessario un try - catch, ma dovrei bloccare tutti gli errori prima una volta aggiunto il check sulla feature risultato
        if (inferenceStrategy instanceof Classification classification) {
            //caso classificazione
            InferenceResult<String> result = packData.ClassificationValue(converted, targetFeature, classification, true);
            System.out.println("Tipo: CLASSIFICATION");
            System.out.println("Predizione: " + result.getResult());
            System.out.println("Popolazione analizzata: " + result.AnalyzedPopulationInc);
            showCorrelation(result);
            //showFeatureCorrelationTable(newCase, retrivalresult, packData, nomiFeature, roles);
        } else if (inferenceStrategy instanceof Regression regression) {
            //caso regressione
            InferenceResult<Double> result = packData.RegressionValue(converted, targetFeature, regression, true);
            System.out.println("Tipo: REGRESSION");
            System.out.println("Valore predetto: " + result.getResult());
            System.out.println("Popolazione analizzata: " + result.AnalyzedPopulationInc);
            showCorrelation(result);
            //showFeatureCorrelationTable(newCase, retrivalresult, packData, nomiFeature, roles);
        } else {
            //ramo in teoria irragiungibile
            System.out.println("Tipo inferenza non supportato");
        }


        System.out.println("================================");

    }

    //stampa la mappa di correlazione, da capire se è questa da far mostrare oppure no
    private void showCorrelation(InferenceResult<?> result) {
        if (result.getCorrelationLevel() != null) {
            System.out.println("----- Correlazioni -----");
            for (Map.Entry<?, InferenceResult.CorrelationType> entry : result.getCorrelationLevel().entrySet()) {
                System.out.println(entry.getKey() + " -> " + entry.getValue());
            }
        }
    }

    //todo questo metodo è potenzialmente sbagliato e non serve, in realtà calcola le distanze
    private void showFeatureCorrelationTable(Case newCase, ArrayList<Pair<Double, Case>> retrivalResult, PackData packData, ArrayList<String> nomiFeature, Hashtable<String, Integer> roles) {
        System.out.println("===== CORRELAZIONE FEATURE PER CASO =====");

        int index = 1;
        for (Pair<Double, Case> p : retrivalResult) {
            System.out.println("Caso #" + index++);
            System.out.println("Distanza totale: " + p.Left);

            for (String featureName : nomiFeature) {
                Integer role = roles.get(featureName);

                if (role == null || role != 1) {
                    continue;
                }

                double featureDistance = newCase.getFeature(featureName).getDistance(p.Right.getFeature(featureName), packData.getMetadataByNome(featureName));

                InferenceResult.CorrelationType corr = mapDistanceToCorrelation(featureDistance);

                System.out.println(featureName + " -> " + corr + " (dist=" + featureDistance + ")");
            }

            System.out.println("--------------------------------");
        }
    }

    //devo fare vedere l'omogeneità dei casi evidenziando le feature che sono simili fra tutti i casi ( es. età tutti a 18 allora verde, viceversa rosso o giallo se solo in parte)

    //metodo accessorio di quello subito sopra che potenzialmente è da eliminare
    private InferenceResult.CorrelationType mapDistanceToCorrelation(double distance) {
        //normalizzazione distanza
        double normalized = distance;
        if (normalized > 1) normalized = 1;
        if (normalized < 0) normalized = 0;

        if (normalized <= 0.33) {
            return InferenceResult.CorrelationType.High;
        }
        if (normalized <= 0.66) {
            return InferenceResult.CorrelationType.Medium;
        }
        return InferenceResult.CorrelationType.Low;
    }


    private String getTargetFeature(PackData packData) {
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();

        for (Map.Entry<String, Integer> entry : roles.entrySet()) {
            if (entry.getValue() != null && entry.getValue() == 2) {
                return entry.getKey();
            }
        }
        return null;
    }




    /*---------------------------------/
              Getter e setter
    /---------------------------------*/

    public boolean canRunExperiment() {
        return canRunExperiment;
    }

    public RetrivalStrategy getRetrivalStrategy() {
        return retrivalStrategy;
    }

    public void setRetrivalStrategy(RetrivalStrategy retrivalStrategy) {
        this.retrivalStrategy = retrivalStrategy;
    }

    public boolean isCanRunExperiment() {
        return canRunExperiment;
    }

    public void setCanRunExperiment(boolean canRunExperiment) {
        this.canRunExperiment = canRunExperiment;
    }

    public HashMap<String, TextField> getRetrivalParameterFields() {
        return retrivalParameterFields;
    }

    public InferenceBase getInferenceStrategy() {
        return inferenceStrategy;
    }

    public void setInferenceStrategy(InferenceBase inference) {
        this.inferenceStrategy = inference;
    }

    public HashMap<String, TextField> getInferenceParameterFields() {
        return inferenceParameterFields;
    }

    public AtomicBoolean getRetrivalParametersSaved() {
        return retrivalParametersSaved;
    }

    public void setRetrivalParametersSaved(boolean retrivalParametersSaved) {
        this.retrivalParametersSaved.set(retrivalParametersSaved);
    }

    public AtomicBoolean getInferenceParametersSaved() {
        return inferenceParametersSaved;
    }

    public void setInferenceParametersSaved(boolean inferenceParametersSaved) {
        this.inferenceParametersSaved.set(inferenceParametersSaved);
    }

    public boolean isSolutionSelected() {
        return isSolutionSelected;
    }

    public void setSolutionSelected(boolean solutionSelected) {
        isSolutionSelected = solutionSelected;
    }

    public void setRetrivalStrategyName(String retrivalStrategyName) {
        this.retrivalStrategyName = retrivalStrategyName;
    }

    public String getRetrivalStrategyName() {
        return retrivalStrategyName;
    }

    public String getInferenceStrategyName() {
        return inferenceStrategyName;
    }

    public void setInferenceStrategyName(String inferenceStrategyName) {
        this.inferenceStrategyName = inferenceStrategyName;
    }

    public boolean isCheckTarget() {
        return checkTarget;
    }

    public boolean isCheckRetrival() {
        return checkRetrival;
    }

    public boolean isCheckInference() {
        return checkInference;
    }

}
