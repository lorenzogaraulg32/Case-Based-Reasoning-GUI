package cbrlib.plugin_components.inference.classificazione;

import cbrlib.caso.CaseResult;
import cbrlib.feature.Feature;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.ClassificationComponent, commonName = "Omogeneita")
@CommonName(name = "Omogeneita")
@OperatorInfo(Inference = true)
public class Omogeneity extends Classification {

    public Omogeneity() {super();}


    /* ******************** Load utility *************************** */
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
        this.High_correlation = Double.parseDouble(parameters.getOrDefault("High_correlation", "0.7"));
        this.Medium_correlation = Double.parseDouble(parameters.getOrDefault("Medium_correlation", "0.5"));
        this.Low_correlation = Double.parseDouble(parameters.getOrDefault("Low_correlation", "0.1"));

        this.RequireParametersSet = true;
    }

    /* ****************** Elaboration ******************** */
    public InferenceResult<String> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature)
    {
        //controllo requisiti valore
        if (analizeResult == null || analizeResult.isEmpty())
        {
            Logger.writeLogsWarn("Analysis", "la Feature: "+TargetFeature+" non ha valori da analizzare");
            return null;
        }

        HashMap<String,Integer> frequencyMap = new HashMap<>();
        int AnalyzedElm = 0;
        for (CaseResult caseElm : analizeResult)
        {
            Feature feature = caseElm.getFeature(TargetFeature);
            if (feature.getValoreToString() != null)
            {
                int tmp = frequencyMap.getOrDefault(feature.getValoreToString(), 0)+1;
                frequencyMap.put(feature.getValoreToString(), tmp);

                AnalyzedElm += 1;
            }
        }

        //calcolo omogeneità
        double homogeneity = 0.0;

        for (HashMap.Entry<String, Integer> entry : frequencyMap.entrySet() )
        {
            //calcolo homogeneita
            double probability = (double) entry.getValue() / AnalyzedElm;
            homogeneity += (probability * probability);
        }


        String HomogenityLevel;
        if (homogeneity >= this.High_correlation)
        {
            HomogenityLevel = "High";
        }
        else if (homogeneity >= this.Medium_correlation)
        {
            HomogenityLevel = "Medium";
        }
        else if (homogeneity >= this.Low_correlation)
        {
            HomogenityLevel = "Low";
        }
        else
        {
            HomogenityLevel = "None";
        }

        Hashtable<String, Double> NumericalInfo = new Hashtable<>(); NumericalInfo.put("Omogenity_number", homogeneity);
        return new InferenceResult<>(HomogenityLevel,null,NumericalInfo,AnalyzedElm);
    }


}
