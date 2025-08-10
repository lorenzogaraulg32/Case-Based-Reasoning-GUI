package cbrlib.plugin_components.type_feature.feature;


import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Objects;
import java.util.Set;

import cbrlib.feature.Feature;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;

public class FeatureComposit implements Feature {
    
    private final String nameElm;

    private final Hashtable<String,Integer> value;

    //valori del range: S1; S2; S3; S4 ; S5

    //attenzione sono solo presenti i valori della feature (non tutti quelli del range)
    // S1 ; s3 ; s4 ;
    //  1   1    1


    /* *******************************************************
     * 
     *  COSTRUTTORI CLASSE
     * 
     * ********************************************************/


    /**
     * Class costruttore
     * @param nameFeature nome della feature contenuto nei metadati
     * @param value valore da tenere in memoria
     */
    public FeatureComposit(String nameFeature, Hashtable<String,Integer> value)
    {
        if (nameFeature == null)
        {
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
    public String getValore() 
    {
        if (this.value == null)
        {
            return null;
        }

        Set<String> keys = this.value.keySet();
        int primo = 0;

        String valueStr="";
        for (String key : keys)
        {
            if (this.value.get(key) == 1)
            {
                if (primo == 0)
                {
                    valueStr = valueStr.concat(key);
                    primo++;
                }
                else
                {
                    valueStr = valueStr.concat("-"+key);
                }
            }
            //else non è nel valore
        }

        return valueStr;

    }

    @Override
    public String getValoreToString() {
        return this.getValore();
    }

    public ArrayList<Object> getValoriToArray()
    {
        ArrayList<Object> valori = new ArrayList<>(this.value.keySet());

        return valori;
    }



    public Integer getIntegerValore(String key) 
    {
        if (this.value == null)
        {
            return null;
        }

        return this.value.get(key);
    }

    
    @Override
    public Double getDistance(Feature elm, Metadata medaD)
    {
        //possibili errori
        if ( !(elm instanceof FeatureComposit) ) //tipo diverso
        {
            Logger.writeLogsErr("FeatureComposit", "getDistance type elm not instanceof FeatureComposit");
            throw new IllegalArgumentException();
            //return 0.00;
        }
        if ( !Objects.equals(elm.getname(), this.nameElm) ) //due feature diverse
        {
            Logger.writeLogsErr("FeatureComposit", "getDistance not same element FeatureComposit");
            throw new IllegalArgumentException();
            //return 0.00;
        }



        // calcolo distanza
        Double dist;
        if( (this.value == null) || ( elm.getValore() == null) )
        {
            dist = 1.0;
            return dist;
        }


        if ( (null != medaD.getDistanceFnc()) && ( null != medaD.getDistanceFnc().calcolateDistance(this, elm)) ) //personalizzato calcolo distanza
        {
            dist = medaD.getDistanceFnc().calcolateDistance(this, elm);
        }
        else //calcolo distanza default
        {

            Double sommatoria_sopra = 0.0;

            for (String tmp: this.value.keySet() )
            {
                int val = this.value.get(tmp);
                int val2 = ((FeatureComposit) elm).getIntegerValore(tmp);

                sommatoria_sopra = ( val * val2 ) + sommatoria_sopra;

            }

            Double sommatoria_sotto_vett1 = 0.0;
            Double sommatoria_sotto_vett2 = 0.0;

            for (String tmp: this.value.keySet() )
            {
                int val = this.value.get(tmp);
                int val2 = ((FeatureComposit) elm).getIntegerValore(tmp);

                sommatoria_sotto_vett1 = Math.pow(val,2.0) + sommatoria_sotto_vett1;
                sommatoria_sotto_vett2 = Math.pow(val2,2.0) +  sommatoria_sotto_vett2;

            }

            sommatoria_sotto_vett1 = Math.sqrt(sommatoria_sotto_vett1);
            sommatoria_sotto_vett2 = Math.sqrt(sommatoria_sotto_vett2);

            dist = 1.0 - ( sommatoria_sopra / (sommatoria_sotto_vett1 * sommatoria_sotto_vett2) );


            //dist = 4.2;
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
        FeatureComposit objFS = (FeatureComposit) obj;

        //se il nome è diverso sono diversi
        if ( !this.nameElm.equals(objFS.nameElm))
        {
            return false;
        }
        //check se le due hashmap sono uguali
        else if ( !Objects.equals(this.value, objFS.value) )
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
