package cbr_multi.gui.experiment;

import cbrlib.packagedata.strategy.Strategy;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class InferenceModel {

    private String strategyName;
    private HashMap<String, TextField> mappaSettings = new HashMap<>();
    private final AtomicBoolean inferenceParameterSaved = new AtomicBoolean(false);
    private Strategy strategy;
    private boolean considered = false;
    private InferenceResult<?> result;

    public InferenceModel() {

    }

    public HashMap<String, TextField> getMappaSettings() {
        return mappaSettings;
    }

    public void setMappaSettings(HashMap<String, TextField> mappaSettings) {
        this.mappaSettings = mappaSettings;
    }

    public AtomicBoolean getInferenceParameterSaved() {
        return inferenceParameterSaved;
    }

    public void setInferenceParameterSaved(boolean inferenceParameterSaved) {
        this.inferenceParameterSaved.set(inferenceParameterSaved);
    }

    public Strategy getStrategy() {
        return strategy;
    }

    public void setStrategy(Strategy strategy) {
        this.strategy = strategy;
    }

    public boolean isConsidered() {
        return considered;
    }

    public void setConsidered(boolean considered) {
        this.considered = considered;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public void setStrategyName(String strategyName) {
        this.strategyName = strategyName;
    }

    public InferenceResult<?> getResults() {
        return result;
    }

    public void setResults(InferenceResult<?> result) {
        this.result = result;
    }
}