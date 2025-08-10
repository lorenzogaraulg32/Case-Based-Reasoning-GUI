package cbrlib.caso;

import cbrlib.feature.Feature;

import java.util.ArrayList;
import java.util.Hashtable;

public class CaseResult {

    private final Hashtable<String, Feature> featureBase = new Hashtable<>();

    private final Hashtable<String, Feature> featureResult = new Hashtable<>();

    /**
     * Rappresenta la distanza dall primo elemento
     */
    private final Double DistanceFrom;

    public CaseResult(Case elm, Hashtable<String, Integer> featureUsage, Double DistanceFrom)
    {
        this.DistanceFrom = DistanceFrom;

        ArrayList<String> keysety = elm.getkeyset();

        for (String key: keysety)
        {
            //feature boh
            if ( featureUsage.get(key) == null )
            {
                featureBase.put( key, elm.getFeature(key) );
            }
            // feature da non considerare
            else if (featureUsage.get(key) == 0 )
            {
                featureBase.put( key, elm.getFeature(key) );
            }
            //feature da considerare solo nel calcolo risultato
            else if (featureUsage.get(key) == 1 )
            {
                featureBase.put( key, elm.getFeature(key) );
            }
            //feature da considerare per il risultato
            else if (featureUsage.get(key) == 2 )
            {
                featureResult.put( key, elm.getFeature(key) );
            }
        }

    }

    public Feature getFeatureBase(String nome)
    {
        return this.featureBase.get(nome);
    }

    public Feature getFeature(String nome)
    {
        return this.featureResult.get(nome);
    }

    public ArrayList<String> getNameFeatureResult()
    {
        return new ArrayList<String>(this.featureResult.keySet());
    }

    public Double getDistanceFrom() {
        return DistanceFrom;
    }


    /**
     * Dato l'array in ingresso ordina le feature nell'vettore uscita
     * sfruttando la corrispondenza posizione nomeFeature
     * @param FeatureNameOrder ogni posizione del vettore corrisponde il nome di una feature
     * @return vettore ordinato delle Feature risultato di un CaseResult
     */
    public ArrayList<Feature> getResultInOrder(ArrayList<String> FeatureNameOrder)
    {
        ArrayList<Feature> risultatoOrdinato = new ArrayList<>();
        for (String elm: FeatureNameOrder )
        {
            risultatoOrdinato.add( this.featureResult.get(elm) );
        }

        return risultatoOrdinato;
    }


}
