package cbrlib.metadata.default_type;

import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.Metadata;

import java.util.Objects;


public abstract class MetadataBase implements Metadata {
    /**
     * Separatore degli elementi nel range
     */
    public static final String SEPARATOREMETADATI = ";";
    public static final String SEPARATOREDATA = "-";

    /**
     * Contiene una copia di cio che è stato letto nel JsonFile
     */
    protected final MetadataProprieta conf;

    //metadati a runtime
    protected Double peso;
    protected Boolean rangeSetted = false;

    /**
     * Contiene la funzione di calcolo della distanza
     */
    protected FeatureDistanceFunction funcDistance;
    
    protected MetadataBase(MetadataProprieta conf, Class<?> tipoOgg)
    {
        this.conf = conf;
        this.ValidateSetPeso(1.0);

        this.conf.tipo = tipoOgg.getAnnotation(CommonName.class).name(); //forzato dalla classe concreta

        //creazione oggetto distanza


    }

    /* ********************************************
     * 
     * COMMON INTERFACE FUNCTION
     * 
     ***************************************/

    @Override
    public String getName() 
    {
        return this.conf.nome;
    }

    @Override
    public String getTipo() 
    {
        return this.conf.tipo;
    }

    @Override
    public Boolean opzionale() 
    {
        return this.conf.opzionale;
    }

    @Override
    public void setPeso(Double peso) 
    {
        this.ValidateSetPeso(peso);
    }

    @Override
    public Double getPeso()
    {
        return this.peso;
    }


    @Override
    public FeatureDistanceFunction getDistanceFnc()
    {
        return this.funcDistance;
    }

    @Override
    public String getDistanceFncToString()
    {
        return this.conf.funzionedistanza;
    }

    /* ********************************************
     * 
     *  UTILITY PROTECTED FUNCTION
     * 
     ***************************************/
    protected void ValidateSetPeso(Double peso)
    {
        this.peso = Objects.requireNonNullElse(peso, 1.0);
    }


}
