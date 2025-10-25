package testparticolari.regression1_edss3_anno;

import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.Regression.validation.RegressionValidator;
import cbrlib.plugin_components.analyze_result.regression.MediaCampionaria;
import cbrlib.plugin_components.analyze_result.regression.VarianzaCampionaria;
import cbrlib.plugin_components.strategyvalidation.LeaveOneOut;
import org.junit.jupiter.api.Test;
import testparticolari.skipTestParticolari;

import java.io.File;

public class esperimento1_regressione {

    @Test
    public void testRegression1_edss3() throws Exception
    {
        if (skipTestParticolari.skipTest == 1) //if specific file not present
        {   return; }

        /* ------------ LOAD DATA --------------------*/

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_Regression.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_edss3.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();

        /* --------------- set fature usage ------------------- */
        try
        {

            System.out.println("settaggio uso anni_a_edss4");
            pack.setUsageFeature("anni_a_edss4", 0);

            System.out.println("settaggio uso Data edss3");
            pack.setUsageFeature("data edss3 (agg. 2015)", 0);

            System.out.println("settaggio uso edss4");
            pack.setUsageFeature("edss4 (agg. 2015)", 0);

            System.out.println("settaggio uso Data edss4");
            pack.setUsageFeature("data edss4 (agg. 2015)", 0);

            System.out.println("settaggio Feature Usage completato");
        }
        catch (Exception e)
        {
            System.out.println("ATTENZIONE!! settaggio feature usage non andato a buon fine");
        }


        /* ------------------ Esperimento --------------------- */
        RegressionValidator regressionValidator = pack.ValidationForRegression("anni_a_edss3",new LeaveOneOut(),10, new MediaCampionaria());

        System.out.println("Mean Absolute Error(MAE): "+regressionValidator.getResultMAE());
        System.out.println("scarto medio del risultato(SME): "+regressionValidator.getResultSME());
        System.out.println("scarto quadratico medio del risultato(RSME): "+regressionValidator.getResultRSME());
        System.out.println("Coefficente di correlazione: "+regressionValidator.getCoefficientOfCorrelation());

    }



    @Test
    public void testRegression2_edss3() throws Exception
    {
        if (skipTestParticolari.skipTest == 1) //if specific file not present
        {   return; }

        /* ------------ LOAD DATA --------------------*/

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_Regression.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_edss3.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();

        /* --------------- set fature usage ------------------- */
        try
        {
            System.out.println("settaggio uso Data edss3");
            pack.setUsageFeature("anni_a_edss4", 0);

            System.out.println("settaggio uso edss3");
            pack.setUsageFeature("edss3 (agg. 2015)", 0);

            System.out.println("settaggio uso edss4");
            pack.setUsageFeature("edss4 (agg. 2015)", 0);

            System.out.println("settaggio uso Data edss4");
            pack.setUsageFeature("data edss4 (agg. 2015)", 0);

            System.out.println("settaggio Feature Usage completato");
        }
        catch (Exception e)
        {
            System.out.println("ATTENZIONE!! settaggio feature usage non andato a buon fine");
        }


        /* ------------------ Esperimento --------------------- */
        RegressionValidator regressionValidator = pack.ValidationForRegression("anni_a_edss3",new LeaveOneOut(),10, new VarianzaCampionaria());

        System.out.println("Mean Absolute Error(MAE): "+regressionValidator.getResultMAE());
        System.out.println("scarto medio del risultato(SME): "+regressionValidator.getResultSME());
        System.out.println("scarto quadratico medio del risultato(RSME): "+regressionValidator.getResultRSME());
        System.out.println("Coefficente di correlazione: "+regressionValidator.getCoefficientOfCorrelation());

    }



}



