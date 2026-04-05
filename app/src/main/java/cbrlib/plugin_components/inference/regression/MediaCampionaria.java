package cbrlib.plugin_components.inference.regression;

import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.RegressionComponent, commonName = "Media_campionaria")
@CommonName(name = "Media_campionaria")
@OperatorInfo(Inference = true, Validation = true)
public class MediaCampionaria extends Regression {

    public MediaCampionaria()
    {
        super();
        this.RequireParametersSet = true;
    }



    /* ********************Load utility*************************** */
    private static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            //Set.of("High_correlation", "Medium_correlation", "Low_correlation")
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

        //result elaboration
        ArrayList<Double> values = this.ValueExtraction(analizeResult, TargetFeature);

        Double sum = 0.0;
        for (Double value: values)
        {
            sum  += value;
        }
        this.AnalyzedCases = values.size();
        //sum becomes mean
        sum = sum / AnalyzedCases;

        return new InferenceResult<>(sum, AnalyzedCases);
    }



    @Override
    public InferenceResult<Double> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature)
    {
        return this.Calcolate(analizeResult,  TargetFeature);
    }



}
