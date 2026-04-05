package cbrlib.plugin_components.inference.regression;

import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.packagedata.strategy.inference.Regression.Regression;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.RegressionComponent, commonName = "Varianza_campionaria")
@CommonName(name = "Varianza_campionaria")
@OperatorInfo(Inference = true)
public class VarianzaCampionaria extends Regression {

    public VarianzaCampionaria() {super(); this.RequireParametersSet = true;}


    /* ********************Load utility*************************** */
    private static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of()

    );

    //store parameter

    @Override
    public ArrayList<String> getParameter()
    {
        return new ArrayList<>(ACCEPTED_PARAMETERS);
    }

    /* ****************** Elaboration ******************** */
    private InferenceResult<Double> Calcolate(ArrayList<CaseResult> analizeResult, String TargetFeature)
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();


        ArrayList<Double> values = this.ValueExtraction(analizeResult, TargetFeature);
        if (values.size() < 2)
        {
            return new InferenceResult<Double>( null, 0 );
        }

        //calcolo media
        Double sum = 0.0;
        for (Double value: values)
        {
            sum  += value;
        }
        this.AnalyzedCases = values.size();
        //sum become mean
        Double mean = sum / AnalyzedCases;

        //calcolo la Varianza Campionaria
        double VarCamp = 0.0;

        for (Double elm: values)
        {
            VarCamp = VarCamp + Math.pow((elm - mean), 2);
        }

        return new InferenceResult<>((((double) 1 / (AnalyzedCases - 1)) * VarCamp), AnalyzedCases);

    }

    @Override
    public InferenceResult<Double> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature)
    {
        return this.Calcolate(analizeResult,  TargetFeature);
    }

}
