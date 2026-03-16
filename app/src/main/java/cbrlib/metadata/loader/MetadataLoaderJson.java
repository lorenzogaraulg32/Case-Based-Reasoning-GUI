package cbrlib.metadata.loader;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.FileInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Set;

import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;


import cbrlib.metadata.default_type.MetadataString;
import cbrlib.logging_exception.logger.ErrorMsg;
import cbrlib.logging_exception.logger.Logger;
import com.google.gson.JsonSyntaxException;

public class MetadataLoaderJson implements MetadataLoader {

    //dove sono i config file
    private final File ConfigFile;
    
    private final Hashtable<String, Metadata> configElm;

    //utility
    private Boolean confFileIsNull = true;

    private Boolean checkHeader = false;

    /**
     * @param ConfigFile deve essere una cartella
     */
    public MetadataLoaderJson(File ConfigFile) throws Exception
    {
        this.ConfigFile = ConfigFile;

        this.configElm = new Hashtable<>();

        //System.out.println(this.ConfigFile.getCanonicalPath());
        if ( (this.ConfigFile != null) && (this.ConfigFile.exists() )&& (this.ConfigFile.length() > 0))
        {
            if (ConfigFile.isDirectory())   //( (ConfigFolder instanceof File) || (!ConfigFolder.isDirectory()) )
            {
                    Logger.writeLogsWarn("CBRChargeConfig", "il configfile è una cartella");
                    throw new IllegalArgumentException(ErrorMsg.ERRORE_FILE_NOT_FOUND+": directory");
            }
        }
        
    }

    public void loadConfig() throws Exception
    {
        if ( (this.ConfigFile != null) && (this.ConfigFile.exists() )&& (this.ConfigFile.length() > 0))
        {
            try {
                this.fromFileToCBRMetaFeature();
            } catch (Exception e) {
                Logger.writeLogsErr("CBRChargeConfig", "il configfile non è valido");
                throw new IllegalArgumentException(e.getLocalizedMessage());

            }
            confFileIsNull = false;
        }
    }

    /**
     *
     * @return insieme dei config
     */
    public Hashtable<String, Metadata> getConfig()
    {
        if(this.confFileIsNull)
        {
            Logger.writeLogsErr("CBRChargeConfig", "il file di configurazione è vuoto o non esiste");
            return null;
        }

        if (this.checkHeader)
        {
            return this.configElm;
        }
        return null;
    }




    /* *************************************************
     * 
     * check/generate CSV Header
     *
     ***************************************************/


    /**
     * Se questa funzione non solleva errori allora è possibile fare la get dei config "getConfig()"
     * 
     * @param first2Line questo vettore deve contenere esattamente DUE ArrayList di String:
     *      <ul>
     *          <li> ogni posizione del primo array list deve contenere il nome di una Feature</li>
     *          <li>ogni posizione del secondo array list deve contenere un valore di una Feature</li>
     *      </ul>
     */
    public void checkHeader(ArrayList<ArrayList<String>> first2Line) throws IllegalArgumentException, IOException
    {
        if(!this.confFileIsNull) //il file di configurazione è vuoto o non esiste
        {
            int keyPresent = 0;
            for (String key : first2Line.get(0)) //ciclo sul CSV header
            {
                if (this.configElm.containsKey(key)) //tutte le feature nel config file devono essere presenti nel CSV header
                {
                    keyPresent++;
                }
                else //viene laciato un warning se quelche feature non è presente nel Config
                {
                    Logger.writeLogsWarn("CBRChargeConfig", "key: "+key+" not present in config");
                }
            }

            if (keyPresent != configElm.size()) //controllo che il primo if venga rispettato
            {
                Logger.writeLogsWarn("CBRChargeConfig", "some feature are not present in CSV file");
                throw new IllegalArgumentException("some feature are not present in CSV file");
            }


        }
        else //il file di configurazione è vuoto o non esiste
        {
            
            this.generateConfigByHeader(first2Line);
            Logger.writeLogsWarn("CBRChargeConfig", "il file e' stato inizializzato ora e' da completare");
            throw new IllegalArgumentException(ErrorMsg.ERRORE_FILE_NOT_FOUND+": il file è stato inizializzato");
        }

        this.checkHeader = true;

    }



    private void generateConfigByHeader(ArrayList<ArrayList<String>> csvHeader) throws IOException
    {
        //salva il default
        File dfFile = new File("default.json");
        FileWriter fw = new FileWriter(dfFile);


        //System.out.println(csvHeader.get(0).toString());
        for (int i = 0; i < csvHeader.get(0).size(); i++) 
        {

            MetadataProprieta mtdconf = MetadataProprieta.defaults();
            mtdconf.nome = csvHeader.get(0).get(i);
            MetadataString def = new MetadataString(mtdconf);

            fw.write(def.toJsonObject().toString());
            fw.write("\n");
        }

        fw.close();
    }



    public Boolean isEmpty()
    {
        return this.configElm.isEmpty();
    }

    public Boolean ContainsByName(String nomeElm)
    {
        return this.configElm.get(nomeElm) != null;
    }

    public void printElmConf(String name,PrintStream out)
    {
        Metadata elm = this.configElm.get(name);

        out.println(this.configElm.get(elm.toJsonObject().toString()));

        
    }
    public void printAllConf(PrintStream out)
    {
        Set<String> keyS = this.configElm.keySet();
        for (String key : keyS) 
        {
            //System.out.println(this.configElm.get(key));
            out.println(this.configElm.get(key).toJsonObject().toString());
        }
        
    }


     /* ********************************************
     * 
     *  READER CONFIG FROM FILE
     * 
     ***************************************/

    /**
     * Carica il file Config formato json
     * 
     * @throws Exception t
     */
    private void fromFileToCBRMetaFeature() throws Exception
    {
        //read config file
        ArrayList<String> config = this.readConfigFile(this.ConfigFile);
        
        //System.out.println(config.toString());

        //validate every line
        for (String tmp : config) 
        {

            //converto la stringa in MetadataConfiguration
            MetadataProprieta cfgLine;
            try {

                cfgLine = new Gson().fromJson(tmp, MetadataProprieta.class);
            }
            catch (IllegalStateException e)
            {
                Logger.writeLogsErr("MetadataLoaderJson", "il formato del file non è valido");
                throw new IllegalArgumentException("il formato del file non è valido");
            }
            catch (JsonSyntaxException e)
            {
                Logger.writeLogsErr("MetadataLoaderJson", "il formato di un JsonObject non è valido");
                throw new IllegalArgumentException("il formato di un JsonObject non è valido");
            }

            //la valido
            if (!cfgLine.isValid()) //se non è valido errore
            {
                Logger.writeLogsErr("MetadataLoaderJson", "Errore dalla validazione MetadataProprieta");
                throw new IllegalArgumentException("Errore dalla validazione MetadataProprieta");
            }

            Metadata metaD = Metadata.newMetadataFromConfiguration(cfgLine);
            if (this.configElm.containsKey(metaD.getName())) //verifico che l'attuale non esista gia
            {
                Logger.writeLogsWarn("CBRChargeConfig", "CBRMetaDati duplicato rilevato ATTENZIONE!!!");
            }
            this.configElm.put(metaD.getName(), metaD);
        }
    }

    /**
     *
     * @param FileWork file dove ci sono i config
     * @return ArrayList<String> ogni stringa è un config file
     * @throws Exception t
     */
    private ArrayList<String> readConfigFile(File FileWork) throws Exception 
    {
        ArrayList<String> ogg = new ArrayList<String>();
        BufferedReader br = null;

            try  {
                Reader isr = new InputStreamReader(new FileInputStream(FileWork));
                br = new BufferedReader(isr);
                String tmpStr = br.readLine();

                while(tmpStr != null)
                {
                    ogg.add(tmpStr);

                    tmpStr = br.readLine();
                }

            }
            catch (FileNotFoundException e) 
            {
                //non fare nulla
            } 
            finally 
            {
                if(br != null)
                    br.close();
            }


        return ogg;
    }

    private ArrayList<MetadataProprieta> readConfigFile2() throws IOException
    {
        final Type listType = new TypeToken< ArrayList<MetadataProprieta> >() {}.getType();
        Gson pp = new Gson();

        Reader rdr = Files.newBufferedReader( this.ConfigFile.toPath());

        return pp.fromJson( rdr , listType);
    }




}
