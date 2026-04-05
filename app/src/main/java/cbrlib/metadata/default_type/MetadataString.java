package cbrlib.metadata.default_type;

import cbrlib.feature.Feature;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.logging_exception.logger.ErrorMsg;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.SupportedOperation;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

@PluginableItem(typeAddon = PluginableType.MetadataType, commonName = "stringa")
@CommonName(name = "stringa")
@SupportedOperation(SupportedType = {OperationType.InferenceClassification, OperationType.ValidationClassification})
public class MetadataString extends MetadataBase {

    //metadati opzionali
    private final ArrayList<String> range;

    public MetadataString(MetadataProprieta conf) {
        super(conf, MetadataString.class);
        this.range = new ArrayList<>(); //instanzio il range

        String rang = conf.range;
        if ((rang != null) && !(conf.range.isBlank())) //quando il range non è ne null ne vuoto
        {
            String[] rangeValues = rang.split(MetadataBase.SEPARATOREMETADATI); //splitto la stringa del range

            this.range.addAll(Arrays.asList(rangeValues)); //converto e aggiungo il range

            this.rangeSetted = true;
        }

        this.setDistanceFnc(this.conf.funzionedistanza);
    }



    /* ********************************************
     *
     *  INTERFACE FUNCTION
     *
     ******************************************/

    @Override
    public void setDistanceFnc(String funcName) {
        try {

            this.funcDistance = FeatureDistanceFunction.choseDistanceFunction(funcName, this);
            this.conf.funzionedistanza = funcName;
        } catch (IllegalArgumentException e) {
            Logger.writeLogsErr("MetadataString", "portorico");
            Logger.writeLogsErr("MetadataString", e.getLocalizedMessage());
        }
    }


    @Override
    public Boolean setRange(String elm) {
        //se lo strongRange è falso aggiungere i nuovi elementi al range?
        if (this.rangeSetted) //se il range è settato dai config non si può modificare
        {
            Logger.writeLogsWarn("CBRMetaDString", "il range è gia settato dai config, non modificabile in run time");
            return false;
        }

        //se il range non è settato si possono aggiungere membri
        Logger.writeLogsWarn("CBRMetaDString", "per la feature: " + this.conf.nome + " range non settato");

        if (!this.range.contains(elm)) {
            this.range.add(elm);
            Logger.WriteLogs("CBRMetaDString", "aggiunto al range value: " + elm);
            return true;
        }

        return false;
    }

    /**
     * @return ArrayList<Object> gli Object sono stringhe
     */
    @Override
    public ArrayList<Object> getRange() {
        //         ArrayList<String>
        return new ArrayList<>(this.range);
    }

    @Override
    public String getRangeToString() {
        String returnobj = "";
        if ((this.range != null) && (this.range.size() > 0)) {
            for (int i = 0; i < this.range.size() - 1; i++) {
                returnobj = returnobj.concat(this.range.get(i) + MetadataBase.SEPARATOREMETADATI);
            }
            returnobj = returnobj.concat(this.range.get(this.range.size() - 1));
        }

        return returnobj;
    }


    @Override
    public Feature newCBRfeature(String value) {
        // CBRfeatureString
        Feature elm = null;
        //controllo opzionale
        if ((value == null) || (value.isBlank())) //se value è nullo o vuoto
        {
            if (this.conf.opzionale) //se il valore è opzionale
            {
                elm = new FeatureString(this.conf.nome, null);
                return elm;
            } else //se il valore non è opzionale
            {
                System.out.println(this.range);
                System.out.println(this.conf.nome);
                System.out.println(this.conf.opzionale);
                throw new IllegalArgumentException("il valore non può essere nullo");
            }
        }


        //check del range
        if (this.rangeSetted) //se il range è settato
        {
            if (this.range.contains(value)) //e il valore è contenuto nel range
            {
                //no warning in questo casso tutto ok
                elm = new FeatureString(this.conf.nome, value);
                return elm;
            } else if (this.conf.strongRange) //se non è contenuto il valore, ma lo strong range è a true è errore
            {
                Logger.writeLogsErr("CBRMetaDString", ErrorMsg.ERRORE_OUT_OF_RANGE);
                throw new IllegalArgumentException(ErrorMsg.ERRORE_OUT_OF_RANGE);
            } else //se il range è settato ma non vincolante ----- solo warn non errore
            {
                Logger.writeLogsWarn("CBRMetaDString", ErrorMsg.ERRORE_OUT_OF_RANGE + " feature: " + this.conf.nome);

                this.rangeSetted = false;
                this.setRange(value);
                this.rangeSetted = true;
            }
        } else //se il range non è settato non posso controllare lo strongrange ----- solo warn non errore
        {
            Logger.writeLogsWarn("CBRMetaDString", "ATTENZIONE per la feature: " + this.conf.nome + " il range non è settato");

            this.setRange(value);
        }

        elm = new FeatureString(this.conf.nome, value);

        return elm;

    }

    public ArrayList<String> getCustomProprieta() {
        return null;
    }

    public int setCustomProperty(HashMap<String, String> parameters) {
        return 0;
    }


    @Override
    public JsonObject toJsonObject() {
        JsonObject elm = this.conf.toJsonObject();
        elm.addProperty("range", this.getRangeToString());

        return elm;
    }



    /* ********************************************
     *
     *  UTILITY PUBLIC FUNCTION
     *
     ***************************************/

}
