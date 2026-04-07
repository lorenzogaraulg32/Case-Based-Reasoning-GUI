package cbr_multi.gui.managers;

import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import static cbr_multi.gui.ControllerGUI.setBadLabel;
import static cbr_multi.gui.ControllerGUI.setGoodLabel;
import static cbr_multi.gui.utility.StrategyValidator.*;

public class ValidationManager {

    //gestionme target
    private String targetFeature;
    private boolean targetFeatureSaved = false;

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

    //gestione validazione
    private ValidationStrategy validationStrategy;
    private String validationStrategyName = "";
    private final HashMap<String, TextField> validationParamFields = new HashMap<>();
    private final AtomicBoolean validationParametersSaved = new AtomicBoolean(false);


    /**
     * Esegue la validazione e ritorna l'oggetto risultato
     */
    public Object runValidation(PackData packData, ValidationStrategy validationStrategy) {

        if (inferenceStrategy instanceof Classification) {
            return packData.validationForClassification(
                    targetFeature,
                    retrivalStrategy,
                    validationStrategy,
                    (Classification) inferenceStrategy
            );
        }

        if (inferenceStrategy instanceof Regression) {
            return packData.validationForRegression(
                    targetFeature,
                    retrivalStrategy,
                    validationStrategy,
                    (Regression) inferenceStrategy
            );
        }

        return null;
    }


    /**
     * Verifica se la validazione è eseguibile
     * Mostra messaggi di errore per notifica all'utente
     *
     * @return {@code true} se è possibile eseguire la validazione, {@code false} altrimenti
     */
    public boolean checkValidationRequisites(Label warn_label, MainManager mainManager) {

        System.out.println("===== DEBUG CHECK VALIDAZIONE =====");
        System.out.println("Target feature: " + targetFeature);
        System.out.println("Inference strategy: " + getInferenceStrategy());
        System.out.println("Inference strategy name: " + getInferenceStrategyName());
        System.out.println("Inference params saved: " + getInferenceParametersSaved().get());

        System.out.println("Retrival strategy: " + getRetrivalStrategy());
        System.out.println("Retrival strategy name: " + getRetrivalStrategyName());
        System.out.println("Retrival params saved: " + getRetrivalParametersSaved().get());

        System.out.println("Validation strategy: " + getValidationStrategy());
        System.out.println("Validation strategy name: " + getValidationStrategyName());
        System.out.println("Validation params saved: " + getValidationParametersSaved().get());
        System.out.println("===================================");


        warn_label.setVisible(true);
        setBadLabel(warn_label);
        String warning = "";


        PackData packData = mainManager.getConfigManager().getPackData();
        if (packData == null) {
            warn_label.setText("Datapack non disponibile");
            return false;
        }


        //check 1 targetFeature sia stata salvata
        warning = checkTarget(targetFeature, targetFeatureSaved);
        if (warning != null) {
            warn_label.setText(warning);
            return false;
        }

        //check 2 retrival Strategy e parametri
        warning = checkretrival(retrivalStrategy, retrivalParametersSaved);
        if (warning != null) {
            warn_label.setText(warning);
            return false;
        }

        //check 3 inference Stategy e parametri
        Metadata targetMetadata = packData.getMetadataByNome(targetFeature);
        warning = checkInferenceSingle(targetMetadata, inferenceStrategy, inferenceParametersSaved);
        if (warning != null) {
            warn_label.setText(warning);
            return false;
        }

        //check 4 validation strategy e parametri
        warning = checkValidation(validationStrategy, validationParametersSaved);
        if (warning != null) {
            warn_label.setText(warning);
            return false;
        }


        //tutti i check passati
        setGoodLabel(warn_label);
        warn_label.setText("La validazione puo' essere eseguita");
        return true;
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

    public String getRetrivalStrategyName() {
        return retrivalStrategyName;
    }

    public void setRetrivalStrategyName(String retrivalStrategyName) {
        this.retrivalStrategyName = retrivalStrategyName;
    }

    public HashMap<String, TextField> getRetrivalParameterFields() {
        return retrivalParameterFields;
    }

    public InferenceBase getInferenceStrategy() {
        return inferenceStrategy;
    }

    public void setInferenceStrategy(InferenceBase inferenceStrategy) {
        this.inferenceStrategy = inferenceStrategy;
    }

    public AtomicBoolean getRetrivalParametersSaved() {
        return retrivalParametersSaved;
    }

    public String getInferenceStrategyName() {
        return inferenceStrategyName;
    }

    public void setInferenceStrategyName(String inferenceStrategyName) {
        this.inferenceStrategyName = inferenceStrategyName;
    }

    public HashMap<String, TextField> getInferenceParameterFields() {
        return inferenceParameterFields;
    }

    public AtomicBoolean getInferenceParametersSaved() {
        return inferenceParametersSaved;
    }

    public String getTargetFeature() {
        return targetFeature;
    }

    public void setTargetFeature(String targetFeature) {
        this.targetFeature = targetFeature;
    }

    public boolean isTargetFeatureSaved() {
        return targetFeatureSaved;
    }

    public void setTargetFeatureSaved(boolean targetFeatureSaved) {
        this.targetFeatureSaved = targetFeatureSaved;
    }

    public ValidationStrategy getValidationStrategy() {
        return validationStrategy;
    }

    public void setValidationStrategy(ValidationStrategy validationStrategy) {
        this.validationStrategy = validationStrategy;
    }

    public String getValidationStrategyName() {
        return validationStrategyName;
    }

    public void setValidationStrategyName(String validationStrategyName) {
        this.validationStrategyName = validationStrategyName;
    }

    public HashMap<String, TextField> getValidationParamFields() {
        return validationParamFields;
    }

    public AtomicBoolean getValidationParametersSaved() {
        return validationParametersSaved;
    }
}
