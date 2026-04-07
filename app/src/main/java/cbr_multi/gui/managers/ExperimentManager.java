package cbr_multi.gui.managers;

import cbr_multi.gui.experiment.InferenceModel;
import cbrlib.caso.Case;
import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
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

import static cbr_multi.gui.utility.StrategyValidator.*;


public class ExperimentManager {

    //gestione retrival strategy
    private RetrivalStrategy retrivalStrategy;
    private String retrivalStrategyName = "";
    private final HashMap<String, TextField> retrivalParameterFields = new HashMap<>();
    private final AtomicBoolean retrivalParametersSaved = new AtomicBoolean(false);

    //gestione inferenza
    private final ArrayList<InferenceModel> possibleInferences = new ArrayList<>();



    /*---------------------------------/
                ESPERIMENTO
    /---------------------------------*/

    /**
     * @param warn_label label da aggiornare per display errori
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
        for (InferenceModel inference : possibleInferences) {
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

    public ArrayList<CaseResult> runRetrival(PackData packData, Case newCase, Label warn_label) {
        ArrayList<CaseResult> converted = new ArrayList<>();
        try {
            ArrayList<Pair<Double, Case>> retrivalresult = packData.getRetrivalResult(newCase, retrivalStrategy);
            int i = 1;
            for (Pair<Double, Case> casePair : retrivalresult) {
                System.out.println("caso #" + i++);
            }
            return converted = packData.fromCaseToCaseResult(retrivalresult);
        } catch (Exception e) {
            e.printStackTrace();
            warn_label.setText("Errore durante il recupero dei casi. Verifica i parametri della strategia di retrieval (0 non è ammesso)");
            return null;
        }

    }

    public boolean runClassificationExperiment(ArrayList<CaseResult> retrived, PackData packData, Label warn_label) {

        String target = getTargetFeature(packData);
        boolean atLeastOne = false;
        try {
            for (InferenceModel i : possibleInferences) {
                if (i.isConsidered()) {
                    atLeastOne = true;
                    i.setResults(packData.applyClasOperator(true, retrived, target, (Classification) i.getStrategy()));
                }
            }
            if (atLeastOne) {
                return true;
            } else {
                warn_label.setText("Nessuna strategia di inferenza selezionata!");
                return false;
            }

        } catch (Exception e) {
            String msg;
            if (e.getCause() != null) {
                msg = e.getCause().getMessage();
            } else {
                msg = e.getMessage();
            }

            if (msg != null && !msg.isBlank()) {
                if (msg.equalsIgnoreCase("this Feature has no metadata")) {
                    warn_label.setText("La feature risultato non ha una configurazione");
                } else if (msg.equalsIgnoreCase("this Feature is not supported for Classification")) {
                    warn_label.setText("Feature non supportata per Classificazione");
                } else if (msg.equalsIgnoreCase("this Operation is not supported for Classification")) {
                    warn_label.setText("Operazione non supportata per Classificazione");
                } else if (msg.equalsIgnoreCase("this Feature is not a Result Feature")) {
                    warn_label.setText("Feature non è impostata come soluzione");
                } else {
                    warn_label.setText("Errore interno");
                }
            } else {
                warn_label.setText("Errore interno");
            }
            return false;
        }

    }

    public boolean runRegressionExperiment(ArrayList<CaseResult> retrived, PackData packData, Label warn_label) {
        String target = getTargetFeature(packData);
        boolean atLeastOne = false;
        try {
            for (InferenceModel i : possibleInferences) {
                if (i.isConsidered()) {
                    atLeastOne = true;
                    i.setResults(packData.applyRegOperator(true, retrived, target, (Regression) i.getStrategy()));

                }
            }
            if (atLeastOne) {
                return true;
            } else {
                warn_label.setText("Nessuna strategia di inferenza selezionata!");
                return false;
            }

        } catch (Exception e) {
            String msg;
            if (e.getCause() != null) {
                msg = e.getCause().getMessage();
            } else {
                msg = e.getMessage();
            }

            if (msg != null && !msg.isBlank()) {
                if (msg.equalsIgnoreCase("this Feature has no metadata")) {
                    warn_label.setText("La feature risultato non ha una configurazione");
                } else if (msg.equalsIgnoreCase("this Feature is not supported for Regression")) {
                    warn_label.setText("Feature non supportata per Regressione");
                } else if (msg.equalsIgnoreCase("this Operation is not supported for Regression")) {
                    warn_label.setText("Operazione non supportata per Regressione");
                } else if (msg.equalsIgnoreCase("this Feature must be not null, or is not a Result Feature")) {
                    warn_label.setText("Feature non è impostata come soluzione o è nulla");
                } else {
                    warn_label.setText("Errore interno");
                }
            } else {
                warn_label.setText("Errore interno");
            }
            return false;
        }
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


    public ArrayList<InferenceModel> getPossibleInferences() {
        return possibleInferences;
    }


}
