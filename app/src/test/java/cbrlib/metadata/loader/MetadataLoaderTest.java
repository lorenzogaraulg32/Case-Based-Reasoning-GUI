package cbrlib.metadata.loader;


import cbrlib.metadata.Metadata;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import com.google.gson.JsonObject;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileWriter;
import java.util.Hashtable;
import java.util.Objects;

public class MetadataLoaderTest {

    private static final File testdir = new File("./src/test/resources");

    @BeforeAll
    static void initFileValido1() throws Exception
    {
        //LoaderPluginable.LoadPluginable();

        ArrayList<JsonObject> metaconf = new  ArrayList<JsonObject>();
        MetadataProprieta mtdconf;
        Metadata def;

        //generazioni config file provaValido.json

        //conf 1
        mtdconf = new MetadataProprieta();
        mtdconf.nome = "pippo"; mtdconf.tipo = "stringa"; mtdconf.range = "S1;S2;S3;S4"; mtdconf.opzionale = true; mtdconf.strongRange = false;
        mtdconf.funzionedistanza = "default"; mtdconf.customProprieta = new Hashtable<>();
        def = Metadata.newMetadataFromConfiguration(mtdconf); metaconf.add(def.toJsonObject());

        //conf2
        mtdconf = new MetadataProprieta();
        mtdconf.nome = "pippo2"; mtdconf.tipo = "composito"; mtdconf.range = "S1;S2;S3;S4"; mtdconf.opzionale = true; mtdconf.strongRange = true;
        mtdconf.funzionedistanza = "default"; mtdconf.customProprieta = new Hashtable<>();
        def = Metadata.newMetadataFromConfiguration(mtdconf); metaconf.add(def.toJsonObject());

        //conf3
        mtdconf = new MetadataProprieta();
        mtdconf.nome = "pippo3"; mtdconf.tipo = "numero"; mtdconf.range = "0;240"; mtdconf.opzionale = true; mtdconf.strongRange = false; mtdconf.funzionedistanza = "default";
        mtdconf.customProprieta = new Hashtable<>();
        def = Metadata.newMetadataFromConfiguration(mtdconf); metaconf.add(def.toJsonObject());

        //conf3
        mtdconf = new MetadataProprieta();
        mtdconf.nome = "obristan"; mtdconf.tipo = "numero"; mtdconf.range = "24;240"; mtdconf.opzionale = false; mtdconf.strongRange = false; mtdconf.funzionedistanza = "default";
        mtdconf.customProprieta = new Hashtable<>();
        def = Metadata.newMetadataFromConfiguration(mtdconf); metaconf.add(def.toJsonObject());



         File dlfile = new File(testdir.getCanonicalPath()+"/provaValido.json");
         FileWriter fw = new FileWriter(dlfile);
         for (JsonObject conf : metaconf)
         {
            fw.write(conf.toString());
            fw.write("\n");
         }
        fw.close();



    }

    @BeforeAll
    static void initFileNonValido1() throws Exception
    {
        //LoaderPluginable.LoadPluginable();

        ArrayList<JsonObject> metaconf;
        MetadataProprieta mtdconf;
        Metadata def;


        //generazioni config file provaNonValido.json
        metaconf = new  ArrayList<JsonObject>();

        //conf 1
        mtdconf = new MetadataProprieta();
        mtdconf.nome = "pippo"; mtdconf.tipo = "stringa"; mtdconf.range = "S1;S2;S3;S4"; mtdconf.opzionale = true; mtdconf.strongRange = false; mtdconf.funzionedistanza = "default";
        mtdconf.customProprieta = new Hashtable<>();
        def = Metadata.newMetadataFromConfiguration(mtdconf); metaconf.add(def.toJsonObject()); //System.out.println(def.toJsonObject().toString());

        //conf2

        JsonObject mtdconf1 = new JsonObject();
        mtdconf1.addProperty("nome","pippo2"); mtdconf1.addProperty("tipo","paletta"); mtdconf1.addProperty("range","S1;S2;S3;S4");
        mtdconf1.addProperty("opzionale",true); mtdconf1.addProperty("strongRange",false);
        metaconf.add(mtdconf1);

        //conf3
        mtdconf = new MetadataProprieta();
        mtdconf.nome = "pippo3"; mtdconf.tipo = "numero"; mtdconf.range = "0;240"; mtdconf.opzionale = true; mtdconf.strongRange = false; mtdconf.funzionedistanza = "default";
        mtdconf.customProprieta = new Hashtable<>();
        def = Metadata.newMetadataFromConfiguration(mtdconf); metaconf.add(def.toJsonObject()); //System.out.println(def.toJsonObject().toString());

        //conf4
        mtdconf = new MetadataProprieta();
        mtdconf.nome = "obristan"; mtdconf.tipo = "numero"; mtdconf.range = "24;240"; mtdconf.opzionale = false; mtdconf.strongRange = false; mtdconf.funzionedistanza = "default";
        mtdconf.customProprieta = new Hashtable<>();
        def = Metadata.newMetadataFromConfiguration(mtdconf); metaconf.add(def.toJsonObject()); //System.out.println(def.toJsonObject().toString());



        File dlfile = new File(testdir.getCanonicalPath()+"/provaNonValido.json");
        FileWriter fw = new FileWriter(dlfile);
        for (JsonObject conf : metaconf)
        {
            fw.write(conf.toString());
            fw.write("\n");
        }
        fw.close();


    }




    @Test void CostructionClass() throws Exception
    {
        File configfile = new File("./src/test/resources/provaValido.json");
        MetadataLoaderJson loader = new MetadataLoaderJson(configfile);
        loader.loadConfig();

        ArrayList<ArrayList<String>> cc = new  ArrayList<ArrayList<String>>();
        ArrayList<String> header = new ArrayList<>();
        header.add("pippo"); header.add("pippo2"); header.add("pippo3"); header.add("obristan");  cc.add(header);

        loader.checkHeader(cc);
        //loader.printAllConf(System.out);

        Hashtable<String, Metadata> metaD = loader.getConfig();
        for (String tmpnome : metaD.keySet())
        {
            Metadata tmpelm = metaD.get(tmpnome);

            //System.out.println(tmpelm.toJsonObject().toString());
        }

    }

    @Test void CostructionClassNoFile() throws Exception
    {
        //File configfile = new File("./src/test/resources/provaValido.json");
        MetadataLoaderJson loader = new MetadataLoaderJson(null);

        ArrayList<ArrayList<String>> cc = new  ArrayList<ArrayList<String>>();
        ArrayList<String> header = new ArrayList<>();
        header.add("pippo"); header.add("pippo2"); header.add("pippo3"); header.add("obristan");  cc.add(header);


        assertThrows(IllegalArgumentException.class, ()-> loader.checkHeader(cc));
        //loader.printAllConf(System.out);

        Hashtable<String, Metadata> metaD = loader.getConfig();
        if (metaD != null)
        {
            fail();
        }




    }


    @Test void CostructionClassConErrore()
    {
        File configfile = new File("./src/test/resources/provaNonValido.json");

        assertThrows(IllegalArgumentException.class, ()->{

            MetadataLoaderJson loader = new MetadataLoaderJson(configfile);
            loader.loadConfig();
            assertNull(loader);
        });
    }



     @AfterAll static void ciao() throws Exception
     {
         //elimina tutti i file nella resource folder
         File testdir = new File("./src/test/resources");
         for (String filename: Objects.requireNonNull(testdir.list()))
         {
             File filetest = new File(testdir.getCanonicalPath()+"/"+filename);
             if ( !filetest.getName().equals(".gitkeep") )
             {
                 FileUtils.deleteQuietly(filetest);
             }
         }

         //elimina il file di default generato
         File defaultFile = new File("./default.json");
         FileUtils.deleteQuietly(defaultFile);
     }



}
