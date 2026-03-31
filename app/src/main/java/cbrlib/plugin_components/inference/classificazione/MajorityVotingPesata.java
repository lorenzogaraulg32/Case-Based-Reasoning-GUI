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
@CommonName(name = "Majority Voting pesato sulla distanza")
public class MajorityVotingPesata extends Classification {

    //private String nameTargetFeature;
    //private ArrayList<CaseResult> Analyzeset;
    //private Double AnalyzedCases;


    public MajorityVotingPesata()
    {
        super();
    }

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

    private Hashtable<String,Double> calcolate()
    {
        //controllo se i parametri e CaseResult caricati
        validateStateForInference();

        this.AnalyzedCases = 0.0;
        Hashtable<String,Double> howManyTimes = new Hashtable<>();

        //conto quante volte un valore compare in una determinata feature
        for (CaseResult caseResult : Analyzeset)
        {
            Feature featureType = caseResult.getFeature(nameTargetFeature);

            //tutti i valori contati devono non essere nulli
            if (featureType.getValoreToString() != null)
            {
                double ValueFeatureCount = howManyTimes.getOrDefault(featureType.getValoreToString(), 0.0);
                howManyTimes.put(featureType.getValoreToString(), ValueFeatureCount + (1.0 - ( caseResult.getDistanceFrom() / this.Analyzeset.size() ) ) );
                this.AnalyzedCases += 1.0;
            }
        }

        return howManyTimes;
    }



    /* ************************* Result and Correlation *************************** */


    @Override
    public InferenceResult<String> getResult()
    {
        Hashtable<String,Double> countedCaseValues = this.calcolate();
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

        return new InferenceResult<>(maxVolteValue, null, this.AnalyzedCases);
    }


    @Override
    public InferenceResult<String> getResultWithInfo()
    {
        // Creo lista di coppie (classe, conteggio) e ordino per conteggio decrescente
        ArrayList<Map.Entry<String, Double>> sortedEntries = new ArrayList<>(this.calcolate().entrySet());
        sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        if (sortedEntries.isEmpty())
        {
            return null;
        }
        String result = sortedEntries.get(0).getKey();


        // Assegno il livello di correlazione in base alla frequenza relativa
        HashMap<String, InferenceResult.CorrelationType> correlationMap = new HashMap<>();
        for (Map.Entry<String, Double> entry : sortedEntries)
        {
            //logica di assegnamento della correlazione
            double freq = (double) entry.getValue() / this.AnalyzedCases;

            if (entry.getKey().equals(result))
            {
                correlationMap.put(entry.getKey(), InferenceResult.CorrelationType.Result);
            }
            else if (freq > this.High_correlation)
            {
                correlationMap.put(entry.getKey(), InferenceResult.CorrelationType.High);
            }
            else if (freq > this.Medium_correlation)
            {
                correlationMap.put(entry.getKey(), InferenceResult.CorrelationType.Medium);
            }
            else if (freq > this.Low_correlation)
            {
                correlationMap.put(entry.getKey(), InferenceResult.CorrelationType.Low);
            }
        }

        return new InferenceResult<>(result, correlationMap, this.AnalyzedCases);
    }























}
