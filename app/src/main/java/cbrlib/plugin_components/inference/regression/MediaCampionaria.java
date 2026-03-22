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

    /* ********************Load utility*************************** */
    private static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of("High_correlation", "Medium_correlation", "Low_correlation")

    );

    //store parameter
    Double High_correlation;
    Double Medium_correlation;
    Double Low_correlation;

    @Override
    public ArrayList<String> getParameter()
    {
        return new ArrayList<>(ACCEPTED_PARAMETERS);
    }

    @Override
    public void setParameter(HashMap<String, String> parameters)
    {
        High_correlation = Double.parseDouble(parameters.getOrDefault("High_correlation", "0.7"));
        Medium_correlation = Double.parseDouble(parameters.getOrDefault("Medium_correlation", "0.5"));
        Low_correlation = Double.parseDouble(parameters.getOrDefault("Low_correlation", "0.1"));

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
        double analyzedCases = values.size();
        //sum becomes mean
        sum = sum / analyzedCases;

        if (sum == 0.0 || sum.isNaN())
            EnableCorrelationCalc = false;


        //Correlation elaboration
        HashMap<Double, InferenceResult.CorrelationType> CorrelationLevel = null;
        if (EnableCorrelationCalc)
        {
            CorrelationLevel = new HashMap<>();

            for (Double val : values)
            {
                // Distanza assoluta dalla media
                double distance = Math.abs(val - sum);
                // Formula di similarità: 1 / (1 + distanza). Range (0, 1]
                double similarity = 1.0 / (1.0 + distance);


                if (similarity > this.High_correlation) //if val have Higher similarity with mean
                {
                    CorrelationLevel.put(val, InferenceResult.CorrelationType.High);
                }
                else if (similarity > this.Medium_correlation) //if val have Medium similarity with mean
                {
                    CorrelationLevel.put(val, InferenceResult.CorrelationType.Medium);
                }
                else if (similarity > this.Low_correlation) //if val have Low similarity with mean
                {
                    CorrelationLevel.put(val, InferenceResult.CorrelationType.Low);
                }
            }
        }



        return new InferenceResult<>(sum, CorrelationLevel, analyzedCases);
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
