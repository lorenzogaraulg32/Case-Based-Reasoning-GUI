package cbrlib.caso;

import java.io.PrintStream;
import java.util.*;

import cbrlib.feature.Feature;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.logging.ErrorMsg;
import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;

public class Case implements Comparable<Case>{
    
    //con l'hash map i duplicati non sono ammessi
    private final HashMap<String, Feature> caso; // metadataNome --> Feature
    public double DistanceFrom = 0.0;



    public Case() //HashMap<String, Feature> entity
    {
        this.caso = new HashMap<String, Feature>();
    }



    /* **************************************
    *
    *  UTILITY FUNCTION
    *
    *******************************************/

    public void addFeature(String nomeFeature, Feature elm) throws IllegalArgumentException
    {
        if ( this.caso.get(nomeFeature) != null )
        {
            Logger.writeLogsErr("Case", ErrorMsg.ERRORE_EXSISTING_ELM +" "+ nomeFeature);
            throw new IllegalArgumentException(ErrorMsg.ERRORE_EXSISTING_ELM);
        }
        this.caso.put(nomeFeature, elm);
    }

    /**
     *
     * @param nomeFeature nome della Feature da rimuovere
     * @apiNote da usare solo per test
     */
    public void removeFeature(String nomeFeature)
    {
        this.caso.remove(nomeFeature);
    }

    public Feature getFeature(String nomeFeature)
    {
        return this.caso.get(nomeFeature);
    }


    public Boolean isEmpty()
    {
        return this.caso.isEmpty();
    }

    public Integer FeatureNumber()
    {
        return this.caso.size();
    }

    public Integer FeatureNotNULL()
    {
        Set<String> keys = this.caso.keySet();

        Integer notnullEntry = 0;
        for (String key: keys)
        {
            Feature ftr = this.caso.get(key);
            if ( ftr.getValore() !=null )
            {
                notnullEntry++;
            }
        }
        return notnullEntry;
    }

    public Boolean ContainsByName(String nomeElm)
    {
        return this.caso.get(nomeElm) != null;
    }

    public ArrayList<String> getkeyset()
    {
        return new ArrayList<>(this.caso.keySet());
    }

    //print item
    public void printFeature(String name, PrintStream out)
    {
        Feature elm = this.caso.get(name);

        //out.print(name +" "+this.entry.get(elm.getValore()));
        out.print( this.caso.get( elm.getValore() ) );
        
    }
    public void printAllFeature(PrintStream out)
    {
        Set<String> keyS = this.caso.keySet();
        for (String key : keyS) 
        {
            //System.out.println(this.configElm.get(key));
            //out.print(key +" "+this.entry.get(key).getValore()+" ");

            out.print(this.caso.get(key).getValore()+" ");
        }
        out.print("\n-----------------------------------------\n");
        
    }

    public JsonObject toJsonObject()
    {
        Set<String> keys = this.caso.keySet();
        JsonObject EntityJson = new JsonObject();

        for (String key: keys)
        {
            Feature ftr = this.caso.get(key);
            if ( ftr.getValore() != null )
            {
                EntityJson.addProperty(key, ftr.getValoreToString());
            }
        }
        return EntityJson;
    }



    /* **************************************
     *
     *  CORE DISTANCE FUNCTION
     *
     *******************************************/

    /**
     * <p> restituisce la distanza tra due elementi CSVRecord</p>
     *
     * @param elm  Entity da cui calcolare la distanza
     * @param metaD  per i dati tipo range verificare che sono la stessa feature
     * @param featureUsage come le feature vengono usate per calcolare la distanza
     * @return Double, distanza dalla Entity passata in ingresso
     */
    public Double getDistance(Case elm, Hashtable<String, Metadata> metaD, Hashtable<String, Integer> featureUsage)
    {
        double distanceTotale = 0.0;
        double pesototale = 0.0;

        Set<String> keyset = this.caso.keySet();

        //per ogni Feature
        for (String key : keyset)
        {
            //verifico che questa feature sia da usare nel calcolo della distanza e che il metadato esista
            if ( ( 1 == featureUsage.get(key) ) && ( metaD.get(key) != null ) )
            {
                //prendo il peso della Feature dai Metadata
                Double pesoFeature = metaD.get(key).getPeso();

                //faccio la media pesata
                                                       //calcolo la distanza tra le due feature
                distanceTotale = ( this.caso.get(key).getDistance(elm.getFeature(key), metaD.get(key) ) * pesoFeature ) + distanceTotale;

                pesototale = pesoFeature + pesototale;
            }

        }

        // media pesata della distanza tra le due Entity
        distanceTotale = distanceTotale / pesototale;

        return distanceTotale;
    }


    @Override
    public int compareTo(@NotNull Case csvRecord)
    {
        return Double.compare(this.DistanceFrom, csvRecord.DistanceFrom);
    }




}
