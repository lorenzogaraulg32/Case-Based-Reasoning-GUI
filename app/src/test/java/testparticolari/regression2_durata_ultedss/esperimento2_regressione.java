package testparticolari.regression2_durata_ultedss;

import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import org.junit.jupiter.api.Test;
import testparticolari.skipTestParticolari;

import java.io.File;

public class esperimento2_regressione {

    @Test
    public void  testparticolari_durata_ultedss() throws Exception {
        if (skipTestParticolari.skipTest == 1) //if specific file not present
        {   return; }


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/MEGAFILESAS_POST_1994.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/MEGAFILESAS_SOLO_colonne_POST_1994.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();


        /* --------------- set fature usage ------------------- */



        /* ------------------ Esperimento --------------------- */




    }




}
