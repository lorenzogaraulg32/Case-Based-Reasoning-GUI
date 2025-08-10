package cbrlib.feature.default_type;

import cbrlib.feature.Feature;
import cbrlib.metadata.Metadata;

import cbrlib.logging.Logger;

import java.util.ArrayList;
import java.util.Objects;


public class FeatureString implements Feature {

    private final String nameElm;
    private final String value;

    /* *******************************************************
     * 
     *  COSTRUTTORE CLASSE
     * 
     * ********************************************************/

    /**
     * Class costruttore
     * @param nameFeature nome della feature contenuto nei metadata
     * @param value valore da tenere in memoria
     */
    public FeatureString(String nameFeature, String value)
    {
        if (nameFeature == null)
        {
            Logger.writeLogsErr("FeatureString", "nameFeature is null");
            throw new IllegalArgumentException("nameFeature is null");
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
    public String getValore() 
    {
        return this.value;
    }

    @Override
    public String getValoreToString()
    {
        return this.value;
    }

    public ArrayList<Object> getValoriToArray()
    {
        ArrayList<Object> valori = new ArrayList<>();
        valori.add(this.value);

        return valori;
    }

    @Override
    public Double getDistance(Feature elm, Metadata medaD)
    {
        //possibili errori
        if ( !(elm instanceof FeatureString) ) //tipo diverso
        {
            Logger.writeLogsErr("CBRelmString", "getDistance type elm not instanceof CBRelmString");
            throw new IllegalArgumentException("getDistance type elm not instanceof CBRelmString");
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



        if ( (medaD != null) && ( ( medaD.getDistanceFnc() != null ) && ( null != medaD.getDistanceFnc().calcolateDistance(this, elm)) ) ) //personalizzato calcolo distanza
        {
            dist = medaD.getDistanceFnc().calcolateDistance(this, elm);
        }
        else //calcolo distanza default
        {
            if (this.value.equals( elm.getValore() ) )
            {
                dist = 0.0;
            }
            else
            {
                dist = 1.0;
            }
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
        if (obj == null || getClass() != obj.getClass())
        {
            return false;
        }
        FeatureString objFS = (FeatureString) obj;

        if ( !(this.nameElm.equals(objFS.nameElm) && this.value.equals(objFS.value)) )
        {
            return false;
        }

        return true;
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(this.nameElm, this.value);
    }



}
