package cbr_multi.gui.utility;

import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.Strategy;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class StrategyValidator {

    public static String checkNumberOfTargets(PackData packData) {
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

        return null;
    }

    public static String checkTarget(String target, boolean targetSaved) {
        if (target == null || target.isBlank()) {
            return "Nessun target selezionnato";
        }
        if (!targetSaved) {
            return "Target non salvato!";

        }
        return null;
    }

    public static String checkretrival(Strategy retrivalStrategy, AtomicBoolean retrivalParametersSaved) {

        if (retrivalStrategy == null) {
            return "Nessuna strategia di recupero selezionata";
        }

        if (!retrivalParametersSaved.get()) {
            return "Valori strategia di recupero non salvati";
        }

        return null;
    }

    public static String checkInferenceSingle(Metadata targetFeatureMetadata, Strategy inferenceStrategy, AtomicBoolean inferenceParametersSaved) {
        if (targetFeatureMetadata == null) {
            return "Metadata del target non disponibile";
        }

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
        return null;
    }

    public static String checkValidation(Strategy validationStrategy, AtomicBoolean validationParametersSaved) {
        if (validationStrategy == null) {
            return "Nessuna strategia di validazione selezionata";
        }
        if (!validationParametersSaved.get()) {
            return "Valori strategia di validazione non salvati";

        }
        return null;
    }

    public static String checkNewCase(String[] casoValues, PackData packData) {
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


}
