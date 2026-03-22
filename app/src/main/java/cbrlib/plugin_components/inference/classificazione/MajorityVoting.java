package cbrlib.plugin_components.inference.classificazione;

import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.caso.CaseResult;
import cbrlib.feature.Feature;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.ClassificationComponent)
@CommonName(name = "Majority Voting")
public class MajorityVoting extends Classification {


    public MajorityVoting()
    {
        super();
    }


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

        High_correlation = Double.parseDouble(parameters.getOrDefault("High_correlation", "0.7"));
        Medium_correlation = Double.parseDouble(parameters.getOrDefault("Medium_correlation", "0.5"));
        Low_correlation = Double.parseDouble(parameters.getOrDefault("Low_correlation", "0.1"));

        this.RequireParametersSet = true;
    }


    /* ************************ Elaboration ************************ */

    private Hashtable<String,Integer> calcolate()
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();

        this.AnalyzedCases = 0.0;
        Hashtable<String,Integer> howManyTimes = new Hashtable<>();

        //conto quante volte un valore compare in una determinata feature
        for (CaseResult caseResult : Analyzeset)
        {
            Feature featureContare = caseResult.getFeature(nameTargetFeature);

            //tutti i valori contati devono non essere nulli
            if (featureContare.getValoreToString() != null)
            {
                int conteggioAttuale = howManyTimes.getOrDefault(featureContare.getValoreToString(), 0);
                howManyTimes.put(featureContare.getValoreToString(), conteggioAttuale + 1);
                this.AnalyzedCases += 1.0;
            }
        }

        // Creo lista di coppie (classe, conteggio) e ordino per conteggio decrescente

        return howManyTimes;
    }



    /* ************************* Result and Correlation *************************** */
    @Override
    public InferenceResult<String> getResult()
    {
        Hashtable<String,Integer> countedCaseValues = this.calcolate();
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



        return new InferenceResult<>(maxVolteValue, null, this.AnalyzedCases);
    }


    @Override
    public InferenceResult<String> getResultWithInfo()
    {
        ArrayList<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(this.calcolate().entrySet());
        sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        if (sortedEntries.isEmpty())
        {
            return null;
        }

        //get Result
        String result = sortedEntries.get(0).getKey();

        // Assegno il livello di correlazione in base alla frequenza relativa
        HashMap<String, InferenceResult.CorrelationType> CorrelationLevel = new HashMap<>();
        for (Map.Entry<String, Integer> entry : sortedEntries)
        {
            //logica di asscegnamento della correlazione per
            double freq = (double) entry.getValue() / this.AnalyzedCases;

            if (entry.getKey().equals(result))
            {
                CorrelationLevel.put(entry.getKey(), InferenceResult.CorrelationType.Result);
            }
            else if (freq > this.High_correlation)
            {
                CorrelationLevel.put(entry.getKey(), InferenceResult.CorrelationType.High);
            }
            else if (freq > this.Medium_correlation)
            {
                CorrelationLevel.put(entry.getKey(), InferenceResult.CorrelationType.Medium);
            }
            else if (freq > this.Low_correlation)
            {
                CorrelationLevel.put(entry.getKey(), InferenceResult.CorrelationType.Low);
            }
        }

        return new InferenceResult<>(result, CorrelationLevel, this.AnalyzedCases);
    }


}
