package cbrlib.plugin_components.strategyretrival;


import cbrlib.caso.Case;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.utils.Pair;

import java.util.*;

@PluginableItem(typeAddon = PluginableType.RetrivalStrategy, commonName = "knn")
@CommonName(name = "knn")
public class knn extends RetrivalStrategy {

    /* accepted parameter */
    private static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of("K_Nearest")
    );

    /* mapped parameter */
    private Integer K;

    public knn()
    {
        super();
        this.K = null;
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
        //K_Nearest Parameter
        String value = parameters.get("K_Nearest");
        if(value == null)
        {
            Logger.writeLogsErr("KFoldIter","value must be not null");
            throw new IllegalArgumentException("Error in KFoldIter, Parameter required must be not null");
        }
        this.K = Integer.parseInt(value);


        this.RequireParametersSet = true;
    }



    /*--------------- calculation part ---------------------------*/


    /**
     * @param input CSVrecord dalla quale calcolare la distanza
     * @implNote k partendo da quello più vicino quanti record prendere
     * @return k entity meno distanti dalla input Entity
     */
    @Override
    public ArrayList<Pair<Double, Case>> calculateRetrivalResult(Case input, ArrayList<Case> dataset, Hashtable<String, Metadata> metaData, Hashtable<String, Integer> featureUsage)
    {
        if (this.K == null || this.K <= 0)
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

            // Insertion sort per mantenere la lista ordinata
            int j = 0;
            while (j < distances.size() && distances.get(j).Left <= distanceRcd)
            {
                j++;
            }

            distances.add(j,new Pair<Double, Case>(distanceRcd,rcd));

            // Rimuovi l'ultimo elemento se la dimensione supera K
            if (distances.size() > this.K)
            {
                distances.remove(distances.size() - 1);
            }

        }


        return distances;
    }






}
