package cbrlib.plugin_components.inference.classificazione;

import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.caso.CaseResult;
import cbrlib.feature.Feature;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.ClassificationComponent, commonName = "Majority Voting pesato sulla distanza")
@CommonName(name = "Majority Voting pesato sulla distanza")
@OperatorInfo(Inference = true, Validation = true)
public class MajorityVotingPesata extends Classification {


    public MajorityVotingPesata()
    {
        super();
        this.RequireParametersSet = true;

    }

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

    private Hashtable<String,Double> calcolate(ArrayList<CaseResult> analizeResult, String TargetFeature)
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();

        this.AnalyzedCases = 0;
        Hashtable<String,Double> howManyTimes = new Hashtable<>();

        //conto quante volte un valore compare in una determinata feature
        for (CaseResult caseResult : analizeResult)
        {
            Feature featureType = caseResult.getFeature(TargetFeature);

            //tutti i valori contati devono non essere nulli
            if (featureType.getValoreToString() != null)
            {
                double ValueFeatureCount = howManyTimes.getOrDefault(featureType.getValoreToString(), 0.0);
                howManyTimes.put(featureType.getValoreToString(), ValueFeatureCount + (1.0 - ( caseResult.getDistanceFrom() / analizeResult.size() ) ) );
                this.AnalyzedCases += 1;
            }
        }

        return howManyTimes;
    }



    /* ************************* Result and Correlation *************************** */


    @Override
    public InferenceResult<String> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature)
    {
        Hashtable<String,Double> countedCaseValues = this.calcolate(analizeResult, TargetFeature);
        //cerco il valore che compare più volte
        String maxVolteValue = null;
        Double numVolteValue = null;

        for (String value : countedCaseValues.keySet() )
        {
            if (maxVolteValue == null)
            {
                maxVolteValue = value;
                numVolteValue = countedCaseValues.get(value);
            }
            else if ( numVolteValue < countedCaseValues.get(value) )
            {
                maxVolteValue = value;
                numVolteValue = countedCaseValues.get(value);
            }
        }

        return new InferenceResult<>(maxVolteValue, this.AnalyzedCases);
    }


}
