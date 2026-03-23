package cbr_multi.gui.managers;

import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import javafx.scene.control.TextField;

import java.util.HashMap;
import java.util.Map;


public class ExperimentManager {


    //Map<String, Class<?>> strategiesMap = LoaderPluginable.getComponents(PluginableType.RetrivalStrategy.label);

    //gestione retrival strategy
    private RetrivalStrategy retrivalStrategy;
    private final HashMap<String, TextField> retrivalParameterFields = new HashMap<>();

    //gestione inferenza
    private InferenceBase inference;
    private final HashMap<String, TextField> inferenceParameterFields = new HashMap<>();

    boolean canRunExperiment = false;




    /*---------------------------------/
              Getter e setter
    /---------------------------------*/

    public boolean canRunExperiment() {
        return canRunExperiment;
    }

    public void setCanRunExperiment(boolean canRunExperiment) {
        this.canRunExperiment = canRunExperiment;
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

    public HashMap<String, TextField> getRetrivalParameterFields() {
        return retrivalParameterFields;
    }

    public InferenceBase getInference() {
        return inference;
    }

    public void setInference(InferenceBase inference) {
        this.inference = inference;
    }

    public HashMap<String, TextField> getInferenceParameterFields() {
        return inferenceParameterFields;
    }
}
