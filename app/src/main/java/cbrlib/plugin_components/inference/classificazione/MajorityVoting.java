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

@PluginableItem(typeAddon = PluginableType.ClassificationComponent, commonName = "Majority Voting")
@CommonName(name = "Majority Voting")
@OperatorInfo(Inference = true, Validation = true)
public class MajorityVoting extends Classification {


    public MajorityVoting()
    {
        super();
        this.RequireParametersSet = true;
    }


    /* ******************** Load utility *************************** */
    private static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of()

    );

    //store parameter

    @Override
    public ArrayList<String> getParameter()
    {
        return new ArrayList<>(ACCEPTED_PARAMETERS);
    }


    /* ************************ Elaboration ************************ */

    private Hashtable<String,Integer> calcolate(ArrayList<CaseResult> analizeResult, String TargetFeature)
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();

        this.AnalyzedCases = 0;
        Hashtable<String,Integer> howManyTimes = new Hashtable<>();

        //conto quante volte un valore compare in una determinata feature
        for (CaseResult caseResult : analizeResult)
        {
            Feature featureContare = caseResult.getFeature(TargetFeature);

            //tutti i valori contati devono non essere nulli
            if (featureContare.getValoreToString() != null)
            {
                int conteggioAttuale = howManyTimes.getOrDefault(featureContare.getValoreToString(), 0);
                howManyTimes.put(featureContare.getValoreToString(), conteggioAttuale + 1);
                this.AnalyzedCases += 1;
            }
        }

        // Creo lista di coppie (classe, conteggio) e ordino per conteggio decrescente

        return howManyTimes;
    }



    /* ************************* Result and Correlation *************************** */
    @Override
    public InferenceResult<String> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature)
    {
        Hashtable<String,Integer> countedCaseValues = this.calcolate( analizeResult,TargetFeature);
        //cerca chi al valore massimo
        String maxVolteValue = null;
        Integer numVolteValue = null;

        //ricerca binaria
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
