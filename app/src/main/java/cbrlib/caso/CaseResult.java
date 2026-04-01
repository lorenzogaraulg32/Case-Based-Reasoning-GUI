package cbrlib.caso;

import cbrlib.feature.Feature;

import java.util.ArrayList;
import java.util.Hashtable;

/**
 * Represents the result of a case evaluation by associating features into separate categories,
 * such as base features and result features, based on usage criteria provided.
 */
public class CaseResult {


    private final Hashtable<String, Feature> featureBase = new Hashtable<>();

    private final Hashtable<String, Feature> featureResult = new Hashtable<>();

    /**
     * Rappresenta la distanza dall primo elemento
     */
    private final Double DistanceFrom;

    /**
     * Costruisce un CaseResult a partire da un Case e dalla tabella di uso delle feature.
     *
     * @param elm caso originale da convertire
     * @param featureUsage mappa che indica come ogni feature deve essere trattata
     *                     (0 = spenta, 1 = base, 2 = risultato)
     * @param DistanceFrom distanza del caso rispetto al caso di riferimento
     */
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

    //specific utility

    /**
     * Restituisce i nomi di tutte le feature base.
     * @return lista dei nomi delle feature base
     */
    public Feature getFeatureBase(String nome)
    {
        return this.featureBase.get(nome);
    }
    /**
     * Restituisce i nomi di tutte le feature base.
     * @return lista dei nomi delle feature base
     */
    public ArrayList<String> getNameFeatureBase()
    {
        return new ArrayList<String>(this.featureBase.keySet());
    }


    /**
     * Restituisce una feature appartenente al gruppo risultato.
     * @param nome nome della feature
     * @return la feature se presente e classificata come risultato, altrimenti null
     */
    public Feature getFeatureResult(String nome)
    {
        return this.featureResult.get(nome);
    }
    /**
     * Restituisce i nomi di tutte le feature risultato.
     *
     * @return lista dei nomi delle feature risultato
     */
    public ArrayList<String> getNameFeatureResult()
    {
        return new ArrayList<String>(this.featureResult.keySet());
    }


    // general utility
    /**
     * Restituisce la distanza del caso rispetto al riferimento.
     *
     * @return distanza calcolata durante la retrieval
     */
    public Double getDistanceFrom() {
        return DistanceFrom;
    }

    public ArrayList<String> getNameFeature()
    {
        ArrayList<String> allNames = new ArrayList<>(this.featureBase.keySet());
        allNames.addAll(this.featureResult.keySet());
        return allNames;
    }


    public Feature getFeature(String nome)
    {
        Feature feature = this.featureBase.get(nome);
        if (feature == null)
        {
            feature = this.featureResult.get(nome);
        }
        return feature;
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
