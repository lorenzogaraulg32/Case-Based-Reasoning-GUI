package cbrlib.plugin_components.type_feature.metadata_feature;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.*;

import cbrlib.metadata.default_type.MetadataBase;

import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.plugin_components.type_feature.feature.FeatureDouble;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.SupportedOperation;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import com.google.gson.JsonObject;

import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugin_components.type_feature.feature.FeatureDouble;
import cbrlib.feature.Feature;
import cbrlib.logging_exception.logger.ErrorMsg;
import cbrlib.logging_exception.logger.Logger;

@PluginableItem(typeAddon = PluginableType.MetadataType)
@CommonName(name = "numero")
@SupportedOperation(SupportedType = {OperationType.InferenceRegression, OperationType.ValidationRegression})
public class MetadataDouble extends MetadataBase {

    public static final Set<String> ACCEPTED_PARAMETERS = Collections.unmodifiableSet(
            Set.of("FormatNumber")
    );


    private final ArrayList<Double> range;
    private final Locale NumberLocalization;


    public MetadataDouble(MetadataProprieta conf)
    {
        super(conf, MetadataDouble.class);
        String rang = conf.range;

        //parsing config to detect format number or Default
        String FormatNumber = conf.customProprieta != null ? conf.customProprieta.get("FormatNumber") : null;
        if (FormatNumber != null)
        {
            this.NumberLocalization = new Locale.Builder().setLanguage(FormatNumber).build();
        }
        else //default
        {
            this.NumberLocalization = null;
        }

        this.range = new ArrayList<>();
 
        if( (rang != null) && !(conf.range.isBlank()) )
        {
            String[] rangeValues = rang.split(MetadataBase.SEPARATOREMETADATI); //splitto la stringa del range
            for (String vlsRange : rangeValues) 
            {
                this.range.add( parsingStringToDouble(vlsRange) );
            }
            this.rangeSetted = true;
        }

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
            Logger.writeLogsErr("MetadataDouble", e.getLocalizedMessage());
        }
    }


    @Override
    public Boolean setRange(String elm) throws NumberFormatException
    {
        if (this.rangeSetted)
        {
            Logger.writeLogsWarn("MetadataDouble", "il range è gia settato dai config, non modificabile in run time");
            return false;
        }


        Double value = parsingStringToDouble(elm);
        if (this.range.isEmpty())
        {
            this.range.add(value);
            Logger.WriteLogs("MetadataDouble", "aggiunto al range value: "+elm);
            return true;
        }


        Double max = Collections.max(this.range);
        Double min = Collections.min(this.range);
        if ( max.equals(min) && this.range.size() < 2)
        {
            this.range.add(value);
            this.range.sort(Double::compare);
            return true;
        }
        else if (value <= min)
        {

            this.range.remove(min);
            this.range.add(value);
            Logger.WriteLogs("MetadataDouble", "aggiunto come minimo al range value: "+elm);
            return true;
        }
        else if (value >= max)
        {
            this.range.remove(max);
            this.range.add(value);
            Logger.WriteLogs("MetadataDouble", "aggiunto come massimo al range value: "+elm);
            return true;
        }

        return false;
    }


    @Override
    public ArrayList<Object> getRange() 
    {
        //         ArrayList<Double>
        return new ArrayList<>(this.range);
    }

    @Override
    public String getRangeToString() 
    {
        String returnobj = "";
        if( (this.range != null) && (this.range.size() > 0) )
        {
            for (int i = 0; i < this.range.size() - 1; i++) {
                returnobj = returnobj.concat(this.range.get(i) + MetadataBase.SEPARATOREMETADATI);
            }
            returnobj = returnobj.concat(Double.toString(this.range.get(this.range.size() - 1)));
        }

        return returnobj;
    }


    @Override
    public Feature newCBRfeature(String value)
    {
        // CBRfeatureString
        Feature elm = null;

        //controllo opzionale
        if ( (value == null) || (value.isBlank()) ) //se value è nullo o vuoto
        {
            if (this.conf.opzionale) //se il valore è opzionale
            {
                elm = new FeatureDouble(this.conf.nome, null);
                return elm;
            }
            else //se il valore non è opzionale
            {
                Logger.writeLogsErr("CBRMetaDDouble", "il valore non può essere nullo");
                throw new IllegalArgumentException("il valore non può essere nullo");
            }
        }


        Double valueD = parsingStringToDouble(value);


        //check del range
        if ( this.rangeSetted ) //se il range è settato
        {
            if( this.checkRange(valueD) ) //e il valore è contenuto nel range
            {
                //no warning in questo casso tutto ok
                elm = new FeatureDouble(this.conf.nome,valueD);
                return elm;
            }
            else if (this.conf.strongRange) //se non è contenuto il valore, ma lo strong range è a true è errore
            {
                Logger.writeLogsErr("CBRMetaDDouble", ErrorMsg.ERRORE_OUT_OF_RANGE);
                throw new IllegalArgumentException(ErrorMsg.ERRORE_OUT_OF_RANGE);
            }
            else //se il range è settato ma non vincolante ----- solo warn non errore
            {
                Logger.writeLogsWarn("CBRMetaDDouble", ErrorMsg.ERRORE_OUT_OF_RANGE+" feature: "+this.conf.nome);

                this.rangeSetted = false;
                this.setRange(value);
                this.rangeSetted = true;
            }
        }
        else //se il range non è settato non posso controllare lo strongrange ----- solo warn non errore
        {
            Logger.writeLogsWarn("CBRMetaDDouble", "ATTENZIONE per la feature: "+this.conf.nome+" il range non è settato");
            this.setRange(value);
        }

        elm = new FeatureDouble(this.conf.nome,valueD);
        return elm;

    }

    public ArrayList<String> getCustomProprieta()
    {
        return new ArrayList<> (ACCEPTED_PARAMETERS);
    }

    public int setCustomProperty(HashMap<String,String> parameters)
    {
        if ( parameters.containsKey("FormatNumber") )
        {
            Logger.writeLogsErr("MetadataDouble", "FormatNumber non è un parametro modifiable a dataset caricato");
        }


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
     *
     ***************************************/

    /**
     * <p>Restituisce true se il range è valido false se non è valido</p>
     * Verifica che value è contenuto in range
     * @param value valori che puo assumere range
     * @return boolean true / false
     */
    private boolean checkRange(Double value)
    {

            Double max = Collections.max(this.range);
            Double min = Collections.min(this.range);

        return (value >= min) && (value <= max);

    }
    

    /* ********************************************
     *
     *  UTILITY PUBLIC FUNCTION
     * 
     ***************************************/


    public Double parsingStringToDouble(String number) {
        double returnValue = 0.0;




        if (this.NumberLocalization != null) //if the user set the numberFormat
        {
            NumberFormat formatter = NumberFormat.getInstance(this.NumberLocalization);
            try
            {
                returnValue = formatter.parse(number).doubleValue();
            }
            catch (ParseException e)
            {
                Logger.writeLogsErr("MetadataDouble","ERRORE PARSING STRING for:"+this.conf.nome+",");
                throw new IllegalArgumentException("ERRORE PARSING STRING for:"+this.conf.nome);
            }

        }
        else //try to detect numberFormat and parse it
        {
            try
            {
                returnValue = MetadataDouble.DetectAndParseNumberFormat(number);
            }
            catch (ParseException e)
            {
                Logger.writeLogsErr("MetadataDouble","ERRORE PARSING STRING for:"+this.conf.nome+",");
                throw new IllegalArgumentException("ERRORE PARSING STRING for:"+this.conf.nome);
            }
        }


        return returnValue;
    }


    public static Double DetectAndParseNumberFormat(String number) throws ParseException
    {
        double returnValue = 0.0;


        //analyse string
        ArrayList<Integer> positionsForComma = new ArrayList<>();
        ArrayList<Integer> positionsForPoint = new ArrayList<>();

        // Iterazione da sinistra
        int i = number.length()-1; //init counter
        while ( (0 < i) &&
                ( positionsForComma.isEmpty() || positionsForPoint.isEmpty() ) &&
                (positionsForComma.size() < 2 && positionsForPoint.size() < 2 )    )
        {
            if (number.charAt(i) == ',') //trovato ','
            {
                positionsForComma.add(i);
            }
            else if (number.charAt(i) == '.') //travato '.'
            {
                positionsForPoint.add(i);
            }

            i -= 1;
        }

        //debug
        //System.out.println("Posizioni da comma: " + positionsForComma.toString());
        //System.out.println("Posizioni da punto: " + positionsForPoint.toString());



        //detect the number format
        if (positionsForComma.isEmpty() && positionsForPoint.isEmpty())
        {
            NumberFormat nf = NumberFormat.getInstance(Locale.getDefault());
            returnValue = nf.parse(number).doubleValue();
            return returnValue;
        }


        //default case trait the separator as decimal separator
        if (positionsForComma.isEmpty() && positionsForPoint.size() == 1)
        {
            //debug
            //System.out.println("comma vuoto, 1 point");

            NumberFormat nf = NumberFormat.getInstance(Locale.US);
            returnValue = nf.parse(number).doubleValue();
            return returnValue;
        }
        else if (positionsForPoint.isEmpty() && positionsForComma.size() == 1)
        {
            //debug
            //System.out.println("point vuoto, 1 comma");

            NumberFormat nf = NumberFormat.getInstance(Locale.ITALIAN);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }

        //more then one character and other empty
        if (positionsForComma.isEmpty() && positionsForPoint.size() > 1) //point is not the separator for decimal
        {
            //debug
            //System.out.println("comma vuoto, 2 point");

            NumberFormat nf = NumberFormat.getInstance(Locale.ITALIAN);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }
        else if (positionsForPoint.isEmpty() && positionsForComma.size() > 1) //comma is not the separator for decimal
        {
            //debug
            //System.out.println("point vuoto, 2 comma");


            NumberFormat nf = NumberFormat.getInstance(Locale.US);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }


        //if I have the position of 2 different separators
        if (positionsForComma.get(0) > positionsForPoint.get(0))
        {
            //debug
            //System.out.println("comma più a sinistra");

            NumberFormat nf = NumberFormat.getInstance(Locale.ITALIAN);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }
        else if (positionsForComma.get(0) < positionsForPoint.get(0))
        {
            //debug
            //System.out.println("comma più a destra");

            NumberFormat nf = NumberFormat.getInstance(Locale.US);
            returnValue = nf.parse(number).doubleValue();

            return returnValue;
        }


        throw new ParseException("Errore durante la lettura delle comma", 0);
    }








}
