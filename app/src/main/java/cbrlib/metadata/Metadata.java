package cbrlib.metadata;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import com.google.gson.JsonObject;

import cbrlib.feature.Feature;
import cbrlib.logging_exception.logger.Logger;

/**
 *
 */

public interface Metadata {

    /**
     * Serve per ottenere il nome della feature
     * @return String nome feature
     */
    public String getName();

    /**
     * Serve per ottenere il Tipo della feature
     * @return String Tipo feature
     */
    public String getTipo();

    /**
     * Serve per sapere se il valore feature è possibile trovarlo come nullo
     * @return Boolean <ul>
     *                   <li> True il valore può essere nullo</li>
     *                   <li> false il valore non può essere nullo</li>
     *                 </ul>
     */
    public Boolean opzionale();

    /**
     * Questa funzione viene usata per cambiare il range dato un valore non contenuto nel range
     *
     * @param elm elemento da aggiungere al range, se possibile
     * @return Boolean <ul>
     *                    <li> True se il range è stato cambiato</li>
     *                    <li> false se il range non è stato cambiato</li>
     *                 </ul>
     */
    public Boolean setRange(String elm);
    public ArrayList<Object> getRange();
    public String getRangeToString();

    //utility peso
    public void setPeso(Double peso);
    public Double getPeso();

    public void setDistanceFnc(String func);
    public FeatureDistanceFunction getDistanceFnc();
    public String getDistanceFncToString();


    /**
     * Questa funzione genera una nuova Feature il tipo è nel metadata
     * @param value della feature
     * @return Feature
     */
    public Feature newCBRfeature(String value);

    /**
     * Trasforma il metadata in una sua rappresentazione in Json
     * @return JsonObject
     */
    public JsonObject toJsonObject();


    /**
     * Questa funzione ritorna le proprietà custom del metadato o null se non esistono
     * @return ArrayList String o null
     */
    public ArrayList<String> getCustomProprieta();


    /**
     * Questa funzione setta le proprietà custom del metadato che ristutuisce
     * @param parameters parametri da settare
     * @return 0 se non ci sono stati errori
     */
    public int setCustomProperty(HashMap<String, String> parameters);



    /* ********************************************
     * 
     *  UTILITY STATIC FUNCTION
     * 
     ***************************************/
    public static Metadata newMetadataFromConfiguration(MetadataProprieta conf) throws Exception
    {
        //LoaderPluginable.LoadPluginable(); //just in case

        Map<String, Class<?>> MetaDati = LoaderPluginable.getComponents(PluginableType.MetadataType.label);
        Class<?> MetaData = MetaDati.get(conf.tipo);
        if (MetaData == null)
        {
            Logger.writeLogsErr("CBRChargeConfig", "qui non mi devo mai trovare");
            throw new IllegalAccessException("errore strano");
        }

        Constructor<?> cons = MetaData.getConstructor(MetadataProprieta.class);
        return (Metadata) cons.newInstance(conf);
    }


    /**
     * this function return the name of all Supported Type of Feature
     * @return ArrayList<String> where String is the name of one of supported types
     */
    public static ArrayList<String> getAllSupportedTypes()
    {
        return LoaderPluginable.getCommonName(PluginableType.MetadataType.label);
    }

    /**
     *
     * @param typeName name of metadata Type es. "stringa"
     * @return "true" is the typename is supported otherwise false
     */
    public static boolean isSupported(String typeName)
    {
        ArrayList<String> typeAccepted = LoaderPluginable.getCommonName(PluginableType.MetadataType.label);
        return typeAccepted.contains(typeName);
    }



}
