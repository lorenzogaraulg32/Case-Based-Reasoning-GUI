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

@PluginableItem(typeAddon = PluginableType.RegressionComponent, commonName = "Omogeneita")
@CommonName(name = "Omogeneita")
@OperatorInfo(Inference = true)
public class Omogeneity extends Regression {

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
    @Override
    public InferenceResult<Double> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature)
    {
        validateStateForInference();

        ArrayList<Double> values = this.ValueExtraction(analizeResult, TargetFeature);
        if (values.size() < 2)
        {
            return new InferenceResult<>(null, 0);
        }

        double somma = 0.0;
        for (Double v : values)
        {
            somma += v;
        }

        double media = somma / values.size();

        double sommaScartiQuadratici = 0.0;
        for (Double v : values)
        {
            double diff = v - media;
            sommaScartiQuadratici += diff * diff;
        }
                                //formula dell omogeneita
                                // 1 / ( 1 + scarto quadratico medio )
        double homogeneity = 1.0 / ( 1.0 + Math.sqrt(sommaScartiQuadratici / values.size()) );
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
        Hashtable<String, String> NumericalInfo = new Hashtable<>(); NumericalInfo.put("Omogenity_Level", HomogenityLevel);
        return new InferenceResult<>(homogeneity, NumericalInfo , null, values.size());
    }




}
