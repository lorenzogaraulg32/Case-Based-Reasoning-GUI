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

@PluginableItem(typeAddon = PluginableType.RegressionComponent, commonName = "Deviazione_Standard")
@CommonName(name = "Deviazione_Standard")
@OperatorInfo(Inference = true)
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

    /* ****************** Elaboration ******************** */
    private InferenceResult<Double> Calcolate(ArrayList<CaseResult> analizeResult, String TargetFeature)
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();


        ArrayList<Double> values = this.ValueExtraction(analizeResult, TargetFeature);
        if (values.size() < 2)
        {
            return new InferenceResult<>();
        }

        //calcolo media
        Double sum = 0.0;
        for (Double value: values)
        {
            sum  += value;
        }
        int analyzedCases = values.size();
        //sum becomes mean
        Double mean = sum / analyzedCases;

        //calcolo la Varianza Campionaria
        double VarCamp = 0.0;

        for (Double elm: values)
        {
            VarCamp = VarCamp + Math.pow((elm - mean), 2);
        }
        double Varianza_Campionaria =  ( (double) 1 / ( analyzedCases - 1 ) ) * VarCamp;


        return new InferenceResult<>(Math.sqrt(Varianza_Campionaria), analyzedCases);
    }


    @Override
    public InferenceResult<Double> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature)
    {
        return this.Calcolate(analizeResult, TargetFeature);
    }


}
