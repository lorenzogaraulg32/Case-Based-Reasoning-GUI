package cbrlib.plugin_components.type_feature.metadata_feature;

import java.util.*;

import cbrlib.metadata.default_type.MetadataBase;
import cbrlib.plugincomponentssystem.annotation.*;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import com.google.gson.JsonObject;

import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugin_components.type_feature.feature.FeatureComposit;
import cbrlib.feature.Feature;
import cbrlib.logging_exception.logger.ErrorMsg;
import cbrlib.logging_exception.logger.Logger;

@PluginableItem(typeAddon = PluginableType.MetadataType, commonName = "composito")
@CommonName(name = "composito")
@SupportedOperation(SupportedType = {OperationType.InferenceClassification})
public class MetadataComposit extends MetadataBase {

    private final ArrayList<String> range;


    public MetadataComposit(MetadataProprieta conf)
    {
        super(conf, MetadataComposit.class);
        String rang = conf.range;


        this.range = new ArrayList<String>();
        //System.out.println("range: " + rang.length());

        if( (rang != null) && !(conf.range.isBlank()) )
        {

            String[] rangeValues = rang.split(MetadataBase.SEPARATOREMETADATI); //splitto la stringa del range

            this.range.addAll( Arrays.asList(rangeValues) ); //converto e aggiungo il range

            this.rangeSetted = true;
        }
        else //politica da decidere
        {
            Logger.writeLogsErr("MetadataComposit", "il range deve essere settato");
            //da commentare se auto calcolare range
            throw new IllegalArgumentException("il range deve essere settato");
        }

        //this.funcDistance = FeatureDistanceFunction.choseDistanceFunction(this.conf.funzionedistanza,this);
        this.setDistanceFnc(this.conf.funzionedistanza);
    }


    /* ********************************************
     * 
     *  INTERFACE FUNCTION
     * 
     ***************************************/

    @Override
    public void setDistanceFnc(String funcName)
    {
        try {

            this.funcDistance = FeatureDistanceFunction.choseDistanceFunction(funcName,this);
            this.conf.funzionedistanza = funcName;
        }
        catch (IllegalArgumentException e)
        {
            Logger.writeLogsErr("MetadataComposit", e.getLocalizedMessage());
        }
    }


    @Override
    public Boolean setRange(String elm)
    {
        if (this.rangeSetted)
        {
            Logger.writeLogsWarn("MetadataComposit", "il range è gia settato dai config, non modificabile in run time");
            return false;
        }


        Logger.writeLogsWarn("MetadataComposit", "per la feature: "+this.conf.nome+" range non settato");
        if (!this.range.contains(elm)) 
        {
            this.range.add(elm);
            return true;
        }
        Logger.WriteLogs("MetadataComposit", "aggiunto al range value: "+elm);

        return false;
    }

    @Override
    public ArrayList<Object> getRange() 
    {
        //         ArrayList<String>
        return new ArrayList<Object>(this.range);
    }

    @Override
    public String getRangeToString() {
        String returnobj = "";

        if( (this.range != null) && (this.range.size() > 0) )
        {
            for (int i = 0; i < this.range.size() - 1; i++)
            {
                returnobj = returnobj.concat(this.range.get(i) + MetadataBase.SEPARATOREMETADATI);
            }
            returnobj = returnobj.concat(this.range.get(this.range.size() - 1));
        }

        return returnobj;
    }



    @Override
    public Feature newCBRfeature(String value)
    {
        Feature elm = null;

        //controllo opzionale
        if ( (value == null) || (value.isBlank()) ) //se value è nullo o vuoto
        {
            if (this.conf.opzionale) //se il valore è opzionale
            {
                elm = new FeatureComposit(this.conf.nome, null);
                return elm;
            }
            else //se il valore non è opzionale
            {
                Logger.writeLogsErr("MetadataComposit", ErrorMsg.ERRORE_NULL_VALUE);
                throw new IllegalArgumentException(ErrorMsg.ERRORE_NULL_VALUE);
            }
        }

        assert value != null;

        Hashtable<String,Integer> composit = new Hashtable<String,Integer>();
        String[] values = value.split(MetadataBase.SEPARATOREDATA); //MetadataBase.SPRRNG
        for (String tmp : values) 
        {
            composit.put(tmp, 1);
        }

        if ( this.rangeSetted ) //se il range è settato
        {
            if( this.rangeCheck(composit) ) //e il valore è contenuto nel range
            {
                //no warning in questo casso tutto ok
                elm = new FeatureComposit(this.conf.nome, composit);
                return elm;
            }
            else if (this.conf.strongRange) //se non è contenuto il valore, ma lo strong range è a true è errore
            {
                Logger.writeLogsErr("MetadataComposit", ErrorMsg.ERRORE_OUT_OF_RANGE);
                throw new IllegalArgumentException(ErrorMsg.ERRORE_OUT_OF_RANGE);
            }
            else //se il range è settato ma non vincolante ----- errore
            {
                //se il valore non è in range allora nullificalo e controlla che non sia opzionale

                //Logger.writeLogsErr("MetadataComposit", ErrorMsg.ERRORE_OUT_OF_RANGE);
                Logger.writeLogsWarn("MetadataComposit", ErrorMsg.ERRORE_OUT_OF_RANGE+" feature: "+this.conf.nome);

                elm = this.newCBRfeature(null);

                //throw new IllegalArgumentException(ErrorMsg.ERRORE_OUT_OF_RANGE);
                return elm;
            }
        }
        else //se il range non è settato non posso controllare lo strongrange ----- solo warn non errore
        {
            Logger.writeLogsWarn("MetadataComposit", "ATTENZIONE per la feature: "+this.conf.nome+" il range non è settato");
        }

        /*
         * se arrivo qua ho dei warning
         * creo l'oggetto e lo restituisco
         */
        elm = new FeatureComposit(this.conf.nome,composit);
        this.setRange(value);


        return elm;
    }


    public ArrayList<String> getCustomProprieta()
    {
        return null;
    }

    public int setCustomProperty(HashMap<String,String> parameters)
    {
        return 0;
    }


    @Override
    public JsonObject toJsonObject()
    {
        JsonObject elm = this.conf.toJsonObject();
        elm.addProperty("range", this.getRangeToString());

        return elm;
    }


    /* ********************************************
     * 
     *  UTILITY PRIVATE FUNCTION
     * 
     ***************************************/

    /**
     * verifica che ogni elemento nel composit è contenuto in range
     * @param composit valori che puo assumere value
     */
    private boolean rangeCheck(Hashtable<String,Integer> composit)
    {
        int eql = 0; //counter valori contenuti anche in ragne

        Set<String> compValue = composit.keySet(); //extract composit key
        int sizeComp = compValue.size(); //numero dei valori contenuti in composit
        
        for (String tmp : this.range) //per ogni chiave in range
        {
            if (compValue.contains(tmp)) //verifica che sia contenuta in range
            {
                eql++; //incremente le uguaglianze
            }
            else
            {
                composit.put(tmp, 0); //se non c'è allora aggiungila e settala a 0

                //this.setRange(tmp); //decommentare se si vuole calcolare il range
            }
        }
        //System.out.println("elm match:"+eql +" range: "+range.toString());
        //System.out.println("size "+compValue.size()+" compValue: "+compValue.toString() + " composit "+ this.composit.toString());

        //se una chiave è contenuta in composit ma non in range eql differirà dai sizeComp
        return eql == sizeComp;
    }



    /* ********************************************
     * 
     *  UTILITY PUBLIC FUNCTION
     * 
     ***************************************/




}
