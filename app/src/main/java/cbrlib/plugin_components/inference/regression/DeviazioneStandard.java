package cbrlib.plugin_components.inference.regression;

import cbrlib.caso.CaseResult;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.packagedata.strategy.inference.Regression.Regression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;

@PluginableItem(typeAddon = PluginableType.RegressionComponent)
@CommonName(name = "Deviazione_Standard")
public class DeviazioneStandard extends Regression {

    public DeviazioneStandard() { super(); this.RequireParametersSet = true; }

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

    @Override
    public void setParameter(HashMap<String, String> parameters) {}

    @Override
    public void load(ArrayList<CaseResult> caseResults, String nameTargetFeature)
    {
        this.Analyzeset = caseResults;
        this.nameTargetFeature = nameTargetFeature;
    }

    /* ****************** Elaboration ******************** */
    private InferenceResult<Double> Calcolate()
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();


        ArrayList<Double> values = this.ValueExtraction();
        if (values.size() < 2)
        {
            return new InferenceResult<>(null, null, 0);
        }

        //calcolo media
        Double sum = 0.0;
        for (Double value: values)
        {
            sum  += value;
        }
        double analyzedCases = values.size();
        //sum becomes mean
        Double mean = sum / analyzedCases;

        //calcolo la Varianza Campionaria
        double VarCamp = 0.0;

        for (Double elm: values)
        {
            VarCamp = VarCamp + Math.pow((elm - mean), 2);
        }
        double Varianza_Campionaria =  ( (double) 1 / ( analyzedCases - 1 ) ) * VarCamp;


        return new InferenceResult<>(Math.sqrt(Varianza_Campionaria), null, analyzedCases);
    }


    @Override
    public InferenceResult<Double> getResult()
    {
        return this.Calcolate();
    }

    @Override
    public InferenceResult<Double> getResultWithInfo() {
        return this.Calcolate();
    }

}
