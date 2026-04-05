package cbrlib.plugin_components.inference.regression;

import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.Set;

@PluginableItem(typeAddon = PluginableType.RegressionComponent, commonName = "Scarto_Quadratico_Medio")
@CommonName(name = "Scarto_Quadratico_Medio")
@OperatorInfo(Inference = true)
public class ScartoQuadraticoMedio extends Regression {

    public ScartoQuadraticoMedio() {super(); this.RequireParametersSet = true;}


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

        double scartoQuadraticoMedio = Math.sqrt(sommaScartiQuadratici / values.size());

        return new InferenceResult<>(scartoQuadraticoMedio, values.size());
    }


}
