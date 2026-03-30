package cbrlib.plugin_components.inference.regression;

import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;

@PluginableItem(typeAddon = PluginableType.RegressionComponent)
@CommonName(name = "Media_campionaria")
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
    //Double High_correlation;
    //Double Medium_correlation;
    //Double Low_correlation;

    @Override
    public ArrayList<String> getParameter()
    {
        return new ArrayList<>(ACCEPTED_PARAMETERS);
    }

    @Override
    public void setParameter(HashMap<String, String> parameters)
    {
        //this.High_correlation = Double.parseDouble(parameters.getOrDefault("High_correlation", "0.7"));
        //this.Medium_correlation = Double.parseDouble(parameters.getOrDefault("Medium_correlation", "0.5"));
        //this.Low_correlation = Double.parseDouble(parameters.getOrDefault("Low_correlation", "0.1"));

        this.RequireParametersSet = true;
    }

    /* ****************** Elaboration ******************** */

    private InferenceResult<Double> Calcolate(Boolean EnableCorrelationCalc)
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();

        //result elaboration
        ArrayList<Double> values = this.ValueExtraction();

        Double sum = 0.0;
        for (Double value: values)
        {
            sum  += value;
        }
        this.AnalyzedCases = values.size();
        //sum becomes mean
        sum = sum / AnalyzedCases;

        if (sum == 0.0 || sum.isNaN())
            EnableCorrelationCalc = false;



        return new InferenceResult<>(sum, AnalyzedCases);
    }



    @Override
    public InferenceResult<Double> getResult()
    {
        return this.Calcolate(false);
    }


    @Override
    public InferenceResult<Double> getResultWithInfo()
    {
        return this.Calcolate(true);
    }



}
