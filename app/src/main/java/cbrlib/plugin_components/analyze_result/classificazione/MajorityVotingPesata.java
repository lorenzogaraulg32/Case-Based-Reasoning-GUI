package cbrlib.plugin_components.analyze_result.classificazione;

import cbrlib.packagedata.classificazione.ClassificationBase;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.caso.CaseResult;
import cbrlib.feature.Feature;

import java.util.ArrayList;
import java.util.Hashtable;

@PluginableItem(typeAddon = PluginableType.ClassificationComponent)
@CommonName(name = "Majority Voting pesato sulla distanza")
public class MajorityVotingPesata extends ClassificationBase {

    public MajorityVotingPesata()
    {
        super();
    }


    @Override
    public void load(ArrayList<CaseResult> analizeResult, String nameFeature)
    {
        //set data
        this.retrivalset = analizeResult;
        this.nomeFeatrureAnalize = nameFeature;
    }


    @Override
    public String calcolate()
    {
        //calcolo conto volta: (1.0 - ( caseResult.getDistanceFrom() / this.retrivalset.size() ) )

        if (this.retrivalset == null)
        {
            throw new IllegalStateException("no retrivalset loaded");
        }

        Hashtable<String,Double> howManyTimes = new Hashtable<>();

        //conto quante volte un valore compare in una determinata feature
        for (CaseResult caseResult : retrivalset)
        {
            Feature featureContare = caseResult.getFeature(nomeFeatrureAnalize);

            //tutti i valori contati devono non essere nulli
            if (featureContare.getValoreToString() != null)
            {
                Double val = howManyTimes.get( featureContare.getValoreToString() );
                if (val == null)
                {
                    howManyTimes.put( featureContare.getValoreToString(), (1.0 - ( caseResult.getDistanceFrom() / this.retrivalset.size() ) ));
                }
                else
                {
                    val += (1.0 - ( caseResult.getDistanceFrom() / this.retrivalset.size() ) );
                    howManyTimes.put( featureContare.getValoreToString(), val );
                }
            }
        }


        //cerco il valore che compare più volte
        String maxVolteValue = null;
        Double numVolteValue = null;

        for (String value : howManyTimes.keySet() )
        {
            if (maxVolteValue == null)
            {
                maxVolteValue = value;
                numVolteValue = howManyTimes.get(value);
            }
            else if ( numVolteValue < howManyTimes.get(value) )
            {
                maxVolteValue = value;
                numVolteValue = howManyTimes.get(value);
            }
        }


        return maxVolteValue;
    }

}
