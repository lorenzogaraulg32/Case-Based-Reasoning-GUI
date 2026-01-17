package cbrlib.plugin_components.strategyretrival;

import cbrlib.caso.Case;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.strategyretrival.RetrivalStrategy;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.utils.Pair;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.RetrivalStrategy)
@CommonName(name = "RangeQuery")
public class RangeQuery extends RetrivalStrategy {

    /* accepted parameter */
    public static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of("Max_Distance")
    );

    /* mapped parameter */
    private Integer Max_Distance;

    public RangeQuery()
    {
        super();
        this.Max_Distance = null;
    }


    /*--------------- setting parameter part ---------------------------*/

    @Override
    public ArrayList<String> getParameter()
    {
        return new ArrayList<>(ACCEPTED_PARAMETERS);
    }

    @Override
    public void setParameter(HashMap<String, String> parameters)
    {
        //Max_Distance Parameter
        String value = parameters.get("Max_Distance");
        if(value == null)
        {
            Logger.writeLogsErr("KFoldIter","value must be not null");
            throw new IllegalArgumentException("Error in KFoldIter, Parameter required must be not null");
        }
        this.Max_Distance = Integer.parseInt(value);


        this.RequireParametersSet = true;
    }

    @Override
    public void setIgnoredCase(ArrayList<Integer> dataset) {

    }


    /*--------------- calculation part ---------------------------*/

    /**
     * @param input CSVrecord dalla quale calcolare la distanza
     * @implSpec Max_Distance tutti i record con distanza minore di questo
     * @return i n elementi che non superano la distanza maxDistance, dall' Entity input
     */
    @Override
    public ArrayList<Pair<Double, Case>> CalculateRetrivalResult(Case input, ArrayList<Case> dataset, Hashtable<String, Metadata> metaData, Hashtable<String, Integer> featureUsage)
    {
        if (this.Max_Distance == null || this.Max_Distance <= 0)
        {
            throw new IllegalArgumentException("K must be set and greater than 0");
        }

        // Lista per memorizzare le distanze e i casi associati
        ArrayList<Pair<Double, Case>> distances = new ArrayList<>();

        for (int i = 0; i < dataset.size(); i++)
        {
            if (this.IgnoredCaseIndex !=null && (this.IgnoredCaseIndex.contains(i) ) )
            {
                continue;
            }


            //calcolo la distanza dal riferimento
            Case rcd = dataset.get(i);
            Double distanceRcd = rcd.getDistance(input, metaData, featureUsage);

            if (Max_Distance < distanceRcd)
            {
                // Insertion sort per mantenere la lista ordinata
                int j = 0;
                while (j < distances.size() && distances.get(j).Left <= distanceRcd)
                {
                    j++;
                }
                distances.add(new Pair<Double, Case>(distanceRcd,rcd));
            }


        }

        return distances;
    }

}
