package cbrlib.metadata;

import java.util.Hashtable;

import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.plugincomponentssystem.annotation.specification.DefaultLabel;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import cbrlib.logging_exception.logger.Logger;

/**
 * <p> questa classe rappresenta un JsonObject deserializzato dal configFile</p>
 */
public class MetadataProprieta {
    
    public String nome;
    public String tipo;
    public String range;
    public Boolean opzionale;
    public Boolean strongRange = false;
    public String funzionedistanza;

    //add the possibility to have custom config proprety
    public Hashtable<String,String> customProprieta;


    public Boolean isValid()
    {
        //nessun valore richiesto è nullo
        if (       (this.nome == null)
                || (this.opzionale == null)
                || (this.strongRange == null)
            )
        {
            return false;
        }



        //validazione del campo "tipo"
        if (this.tipo == null) 
        {
            Logger.writeLogsErr("MetadataConfiguration", "il tipo di questa feature non è valido!, il tipo è nullo");
            return false;
        }

        if (!Metadata.isSupported(this.tipo)) //verifico che il tipo inserito sia valido
        {
            Logger.writeLogsErr("MetadataConfiguration", "il tipo di questa feature non è valido! tipo non valido: "+this.tipo);
            return false;
        }

        //validazione del campo "funzionedistanza"
        if (this.funzionedistanza == null)
        {
            Logger.writeLogsErr("MetadataConfiguration", "il DistanceFunctionType non è valido! il tipo è nullo");
            return false;
        }

        if ( !FeatureDistanceFunction.isSupported(this.funzionedistanza) ) //verifico che il tipo inserito sia valido
        {
            Logger.writeLogsErr("MetadataConfiguration", "il DistanceFunctionType non è valido! tipo non valido: "+this.funzionedistanza);
            return false;
        }

        return true;
    }


    public JsonObject toJsonObject()
    {
        JsonObject conf = new JsonObject();

        if (this.nome == null) 
        {
            this.nome = "";
        }
        conf.addProperty("nome", this.nome);
        
        if (this.tipo == null) 
        {
            this.tipo = DefaultLabel.DEFAULTMETADATA.label;
        }
        conf.addProperty("tipo", this.tipo);

        if (this.opzionale == null) 
        {
            this.opzionale = true;
        }
        conf.addProperty("opzionale", this.opzionale);

        if (this.strongRange == null) 
        {
            this.strongRange = false;
        }
        conf.addProperty("strongRange", this.strongRange);

        if (this.funzionedistanza == null)
        {
            this.funzionedistanza = "default";
        }
        conf.addProperty("funzionedistanza", this.funzionedistanza);


        Gson tmpConvert = new Gson();
        JsonObject tmpCustomConf = tmpConvert.toJsonTree(this.customProprieta).getAsJsonObject();
        conf.add("customProprieta", tmpCustomConf);

        return conf;
    }

     public static MetadataProprieta defaults()
    {
        var m = new MetadataProprieta();
        m.nome = "";
        m.range = "";
        m.tipo = "stringa";
        m.opzionale = true;
        m.strongRange = false;
        m.funzionedistanza = "default";
        m.customProprieta = new Hashtable<>();

        return m;
    }




}
