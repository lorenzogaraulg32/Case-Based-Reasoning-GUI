package testparticolari.classificazione2_edss4;

import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.plugin_components.analyze_result.classificazione.MajorityVoting;
import org.junit.jupiter.api.Test;
import testparticolari.skipTestParticolari;

import java.io.File;


public class esperimento2_classificazione {

    @Test
    public void esperimento_edss4() throws Exception
    {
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
            //**OPTIONAL: set fature usage**
        try
        {
            System.out.println("settaggio uso Ultedss");
            pack.setUsageFeature("ULTEDSS", 0);

            System.out.println("settaggio uso Data edss3");
            pack.setUsageFeature("data edss3 (agg. 2015)", 0);

            System.out.println("settaggio uso edss4");
            pack.setUsageFeature("edss3 (agg. 2015)", 0);

            System.out.println("settaggio uso Data edss4");
            pack.setUsageFeature("data edss4 (agg. 2015)", 0);

            System.out.println("settaggio Feature Usage completato");
        }
        catch (Exception e)
        {
            System.out.println("ATTENZIONE!! settaggio feature usage non andato a buon fine");
        }


        /* ------------------ Esperimento --------------------- */

        MulticlassConfusionMatrix  Matrix = pack.ValidationForClassification("edss4 (agg. 2015)", new MajorityVoting());

        System.out.println("Multiclass confusion matrix Result:");
        System.out.println("Accuracy: "+Matrix.getAccuracy().doubleValue());



    }


}
