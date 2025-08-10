package cbrlib.plugin_components.type_feature.feature;

import cbrlib.feature.Feature;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;

import java.util.ArrayList;
import java.util.Objects;

public class FeatureDouble implements Feature {

    private final String nameElm;
    private final Double value;


    /* *******************************************************
     * 
     *  COSTRUTTORI CLASSE
     * 
     *********************************************************/

    /**
     * Class costruttore
     * @param nameFeature nome della feature contenuto nei metadati
     * @param value valore da tenere in memoria
     */
    public FeatureDouble(String nameFeature, Double value)
    {
        if (nameFeature == null) {
            //TODO add log
            throw new IllegalArgumentException("questo campo non può essere nullo");
        }
        this.nameElm = nameFeature;
        this.value = value;
    }


    /* ********************************************
     * 
     *  INTERFACE FUNCTION
     * 
     ***************************************/
    
    
    @Override
    public String getname() 
    {
        return this.nameElm;
    }

    @Override
    public Double getValore() 
    {
        return this.value;
    }

    public String getValoreToString()
    {
        return this.value.toString();
    }

    public ArrayList<Object> getValoriToArray()
    {
        ArrayList<Object> valori = new ArrayList<>();
        valori.add(this.value);

        return valori;
    }

    /* pp
     @Override
     public Object getNormalizedValore() {
         if (range == null)
         {
             return null;
         }

         Double max = Collections.max(this.range);
         Double min = Collections.min(this.range);

         return (this.value - min)/(max - min);

     }*/

    @Override
    public Double getDistance(Feature elm, Metadata medaD)
    {
        //possibili errori
        if ( !(elm instanceof FeatureDouble) ) //tipo diverso
        {
            Logger.writeLogsErr("CBRelmString", "getDistance type elm not instanceof CBRelmString");
            throw new IllegalArgumentException();
            //return 0.00;
        }
        if ( !Objects.equals(elm.getname(), this.nameElm) ) //due feature diverse
        {
            Logger.writeLogsErr("CBRelmString", "getDistance not same element CBRelmString");
             throw new IllegalArgumentException();
            //return 0.00;
        }



        // calcolo distanza
        Double dist;
        if( (this.value == null) || (elm.getValore() == null) )
        {
            dist = 1.0;
            return dist;
        }

        if ( (null != medaD.getDistanceFnc()) && ( null !=medaD.getDistanceFnc().calcolateDistance(this, elm)) ) //personalizzato calcolo distanza
        {
            dist = medaD.getDistanceFnc().calcolateDistance(this, elm);
        }
        else //calcolo distanza default
        {
            /*
               |A-B|
            ----------------
               max-min  range
            */
            dist = Math.abs( (Double) elm.getValore() - this.value);

            dist = dist / ( (Double) medaD.getRange().get(1) - (Double) medaD.getRange().get(0) );

        }

        return dist;
    }

    /* ********************************************
     *
     *  GENERICS FUNCTION
     *
     ***************************************/
    @Override
    public boolean equals(Object obj)
    {
        // Controlla se l'oggetto è null o di un tipo diverso
        if (obj == null || this.getClass() != obj.getClass())
        {
            return false;
        }
        FeatureDouble objFS = (FeatureDouble) obj;

        //se il nome è diverso sono diversi
        if ( !this.nameElm.equals(objFS.nameElm))
        {
            return false;
        }
        //controllo se i valori sono diversi
        else if ( !Objects.equals(this.value, objFS.value))
        {
            return false;
        }

        //se non false allora true
        return true;
    }


    @Override
    public int hashCode()
    {
        return Objects.hash(this.nameElm, this.value);
    }



}
