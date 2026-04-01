package testparticolari.regression1_edss3_anno;

import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.Regression.validation.ValidationRegressionFoldsResults;

import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import cbrlib.plugin_components.strategyretrival.knn;
import cbrlib.plugin_components.strategyvalidation.KFold;
import cbrlib.plugin_components.strategyvalidation.LeaveOneOut;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.HashMap;

/**
 * NOTA: Le classi che iniziano con "Esperimento" sono escluse dall'esecuzione dei test
 * tramite configurazione Gradle. Verificare il file build.gradle per i dettagli.
 * <p>
 * Per sbloccare l'esecuzione di questi test, rimuovere o commentare la seguente riga nel file build.gradle:
 * exclude '**\Esperimento*.class'
 * </p>
 * */
public class Esperimento1RegressioneTest {

    @Test
    public void testRegression1_edss3() throws Exception
    {

        /* ------------ LOAD DATA --------------------*/

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_Regression.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_edss3.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();

        /* ------------------ Esperimento --------------------- */
        System.out.println("\n\n ================= Inference ===============\n\n");
        String FeatureValidation = "anni_a_edss3";

        try
        {
            //set result feature
            System.out.println("settaggio uso "+FeatureValidation);
            pack.setUsageFeature(FeatureValidation, 2);

            //**OPTIONAL: set fature usage**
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


        //retrival Strategy
        RetrivalStrategy RtvlStrtg = new knn();                         //fare la k-nn con limite kNeighbors
            //predispongo i parametri per la retrival Strategy
            HashMap<String, String> param = new HashMap<>(); param.put("K_Nearest",String.valueOf(10));
        RtvlStrtg.setParameter(param);

        //inference Strategy
        Regression clsStrg = Regression.newRegressionStrategy("Media_campionaria");
            //predispongo la classe con i suoi parametri
            HashMap<String, String> paramClsStrg = new HashMap<>();
            //paramClsStrg.put("High_correlation",String.valueOf(0.8));
            //paramClsStrg.put("Medium_correlation",String.valueOf(0.5));
            //paramClsStrg.put("Low_correlation",String.valueOf(0.2));
            //set parametri per il classificatore
        clsStrg.setParameter(paramClsStrg);


        //Validation Strategy
        ValidationStrategy VldtnStrtg = new LeaveOneOut();
            //predispongo i parametri per la Validation Strategy
            //HashMap<String, String> paramValidation = new HashMap<String,String>(); paramValidation.put("testSetSize",String.valueOf(80));
        //VldtnStrtg.setParameter(paramValidation);

        //init
        ValidationRegressionFoldsResults regressionValidator = pack.validationForRegression(FeatureValidation,RtvlStrtg,VldtnStrtg, clsStrg);

        System.out.println("\n\n ================= Result ===============\n\n");

        System.out.println("Mean Absolute Error(MAE): "+regressionValidator.getAverageMAE());
        System.out.println("scarto medio del risultato(SME): "+regressionValidator.getAverageSME());
        System.out.println("scarto quadratico medio del risultato(RSME): "+regressionValidator.getAverageRSME());
        System.out.println("Coefficente di correlazione: "+regressionValidator.getAverageCOC());

    }



    @Test
    public void testRegression2_edss3() throws Exception
    {

        /* ------------ LOAD DATA --------------------*/

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_Regression.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned_edss3.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();

        /* ------------------ Esperimento --------------------- */
        System.out.println("\n\n ================= Inference ===============\n\n");
        String FeatureValidation = "anni_a_edss3";

        try
        {
            //set result feature
            System.out.println("settaggio uso "+FeatureValidation);
            pack.setUsageFeature(FeatureValidation, 2);

            //**OPTIONAL: set fature usage**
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


        //retrival Strategy
        RetrivalStrategy RtvlStrtg = new knn();                         //fare la k-nn con limite kNeighbors
        //predispongo i parametri per la retrival Strategy
        HashMap<String, String> param = new HashMap<>(); param.put("K_Nearest",String.valueOf(10));
        RtvlStrtg.setParameter(param);

        //inference Strategy
        Regression clsStrg = Regression.newRegressionStrategy("Media_campionaria");
        //predispongo la classe con i suoi parametri
        HashMap<String, String> paramClsStrg = new HashMap<>();
        //paramClsStrg.put("High_correlation",String.valueOf(0.8));
        //paramClsStrg.put("Medium_correlation",String.valueOf(0.5));
        //paramClsStrg.put("Low_correlation",String.valueOf(0.2));
        //set parametri per il classificatore
        clsStrg.setParameter(paramClsStrg);


        //Validation Strategy
        ValidationStrategy VldtnStrtg = new KFold();
            //predispongo i parametri per la Validation Strategy
            HashMap<String, String> paramValidation = new HashMap<>(); paramValidation.put("Kiteration",String.valueOf(76));
        VldtnStrtg.setParameter(paramValidation);

        //init
        ValidationRegressionFoldsResults regressionValidator = pack.validationForRegression(FeatureValidation,RtvlStrtg,VldtnStrtg, clsStrg);

        System.out.println("\n\n ================= Result ===============\n\n");

        System.out.println("Mean Absolute Error(MAE): "+regressionValidator.getAverageMAE());
        System.out.println("scarto medio del risultato(SME): "+regressionValidator.getAverageSME());
        System.out.println("scarto quadratico medio del risultato(RSME): "+regressionValidator.getAverageRSME());
        System.out.println("Coefficente di correlazione: "+regressionValidator.getAverageCOC());

    }



}



