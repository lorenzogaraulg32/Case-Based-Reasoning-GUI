package testparticolari.classificazione1_edss3;

import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.packagedata.classificazione.validation.ValidationClassificationFoldsResults;
import cbrlib.packagedata.strategy.strategyretrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.strategyvalidation.ValidationStrategy;
import cbrlib.plugin_components.analyze_result.classificazione.MajorityVoting;
import cbrlib.plugin_components.analyze_result.classificazione.MajorityVotingPesata;
import cbrlib.plugin_components.strategyretrival.knn;
import cbrlib.plugin_components.strategyvalidation.LeaveOneOut;
import cbrlib.plugin_components.strategyvalidation.RandomizeCrossValidation;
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
public class Esperimento1ClassificazioneTest {

    @Test
    public void esperimento1() throws Exception
    {


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();


        /* ------------------ Esperimento --------------------- */
        System.out.println("\n\n ================= Inference ===============\n\n");
        //TARGET_EDSS3 , edss3 (agg. 2015)
        //Feature Target
        String FeatureValidation = "TARGET_EDSS3";



        try
        {
            //set result feature
            System.out.println("settaggio uso "+FeatureValidation);
            pack.setUsageFeature(FeatureValidation, 2);

            //**OPTIONAL: set fature usage**
            System.out.println("settaggio uso Ultedss");
            pack.setUsageFeature("ULTEDSS", 0);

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


        //retrival Strategy
        RetrivalStrategy RtvlStrtg = new knn();                         //fare la k-nn con limite kNeighbors
        //predispongo la classe per la k-nn e setto i parametri
        HashMap<String, String> paramRetrival = new HashMap<>(); paramRetrival.put("K_Nearest",String.valueOf(10));
        RtvlStrtg.setParameter(paramRetrival);


        //Validation Strategy
        ValidationStrategy VldtnStrtg = new LeaveOneOut();
        HashMap<String, String> paramValidation = new HashMap<>(); paramValidation.put("testSetSize",String.valueOf(80));
        VldtnStrtg.setParameter(paramValidation);

        ValidationClassificationFoldsResults Matrixs = pack.ValidationForClassification(FeatureValidation,RtvlStrtg, VldtnStrtg, new MajorityVotingPesata());
        MulticlassConfusionMatrix ConfusionMatt = Matrixs.getMulticlassConfusionMatrix(0);

        System.out.println("\n\n ================= Result ===============\n\n");

        System.out.println("Multiclass confusion matrix Result for "+FeatureValidation+ ":");
        System.out.println("using MajorityVoting" + ": ");

        //risultati generici
        System.out.println("Accuracy General: "+ Matrixs.getAverageAccuracy());
        System.out.println("Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationAccuracy());
        System.out.println("Weighted Accuracy: "+Matrixs.getAverageWeightedAccuracy());
        System.out.println("Weighted Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationWeightedAccuracy());
        System.out.println("Balanced Accuracy" + ": "+Matrixs.getAverageBalancedAccuracy());
        System.out.println("Balanced Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationBalancedAccuracy());

        //risultati per classi
        for (String tmplabel : Matrixs.getAllClassLabel())
        {
            System.out.println("--------------------------------");
            System.out.println("per la label: "+tmplabel+"\n");

            System.out.println("Precision: "+ Matrixs.getAverageClassPrecision(tmplabel));
            System.out.println("Sensitivity: "+ Matrixs.getAverageClassRecall(tmplabel));
            System.out.println("F1 Score: "+Matrixs.getAverageClassF1Score(tmplabel));
        }

        //print matrix
        System.out.println("-----------------------------");
        System.out.println("print matrix confusion\n");

        int sizeMatrix = ConfusionMatt.getArrayListOfClassLabel().size();

        System.out.println(ConfusionMatt.getArrayListOfClassLabel().toString());
        for (int i = 0; i < sizeMatrix; i++)
        {
            for (int j = 0; j < sizeMatrix; j++)
            {
                System.out.print(ConfusionMatt.getMatrixCell(i, j)+" ");
            }
            System.out.println();
        }


    }

    @Test
    public void esperimento2() throws Exception
    {


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();

        /* ------------------ Esperimento --------------------- */
        System.out.println("\n\n ================= Inference ===============\n\n");
        //TARGET_EDSS3 , edss3 (agg. 2015)
        String FeatureValidation = "TARGET_EDSS3";

        try
        {
            //set result feature
            System.out.println("settaggio uso "+FeatureValidation);
            pack.setUsageFeature(FeatureValidation, 2);

            //**OPTIONAL: set fature usage**
            System.out.println("settaggio uso Ultedss");
            pack.setUsageFeature("ULTEDSS", 0);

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


        //retrival Strategy
        RetrivalStrategy RtvlStrtg = new knn();                         //fare la k-nn con limite kNeighbors
        //predispongo la classe per la k-nn e setto i parametri
        HashMap<String, String> paramRetrival = new HashMap<>(); paramRetrival.put("K_Nearest",String.valueOf(10));
        RtvlStrtg.setParameter(paramRetrival);


        //Validation Strategy
        ValidationStrategy VldtnStrtg = new RandomizeCrossValidation();
        HashMap<String, String> paramValidation = new HashMap<>(); paramValidation.put("testSetSize",String.valueOf(80));
        VldtnStrtg.setParameter(paramValidation);


        ValidationClassificationFoldsResults Matrixs = pack.ValidationForClassification(FeatureValidation,RtvlStrtg, VldtnStrtg, new MajorityVoting());
        MulticlassConfusionMatrix ConfusionMatt = Matrixs.getMulticlassConfusionMatrix(0);

        System.out.println("\n\n ================= Result ===============\n\n");

        System.out.println("Multiclass confusion matrix Result for "+FeatureValidation);
        System.out.println("using MajorityVotingPesata" + ": ");

        //risultati generici
        //risultati generici
        System.out.println("Accuracy General: "+ Matrixs.getAverageAccuracy());
        System.out.println("Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationAccuracy());
        System.out.println("Weighted Accuracy: "+Matrixs.getAverageWeightedAccuracy());
        System.out.println("Weighted Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationWeightedAccuracy());
        System.out.println("Balanced Accuracy" + ": "+Matrixs.getAverageBalancedAccuracy());
        System.out.println("Balanced Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationBalancedAccuracy());

        //risultati per classi
        for (String tmplabel : ConfusionMatt.getArrayListOfClassLabel())
        {
            System.out.println("--------------------------------");
            System.out.println("per la label: "+tmplabel+"\n");

            System.out.println("Precision: "+ Matrixs.getAverageClassPrecision(tmplabel));
            System.out.println("Sensitivity: "+ Matrixs.getAverageClassRecall(tmplabel));
            System.out.println("F1 Score: "+Matrixs.getAverageClassF1Score(tmplabel));
        }

        //print matrix
        System.out.println("-----------------------------");
        System.out.println("print matrix confusion\n");

        int sizeMatrix = ConfusionMatt.getArrayListOfClassLabel().size();

        System.out.println(ConfusionMatt.getArrayListOfClassLabel().toString());
        for (int i = 0; i < sizeMatrix; i++)
        {
            for (int j = 0; j < sizeMatrix; j++)
            {
                System.out.print(ConfusionMatt.getMatrixCell(i, j)+" ");
            }
            System.out.println();
        }



    }


    @Test
    public void esperimento3() throws Exception
    {


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.CSV");

        MetadataLoader loaderMT = new MetadataLoaderJson(configfile);
        CaseLoader loaderCS = new CaseLoaderCSV(fileCS);

        Loader controllerLoad = new Loader(loaderCS, loaderMT);

        PackData pack = controllerLoad.getPackData();

        /* ------------------ Esperimento --------------------- */
        System.out.println("\n\n ================= Inference ===============\n\n");
                    //TARGET_EDSS3 , edss3 (agg. 2015)
        String FeatureValidation = "TARGET_EDSS3";

        try
        {
            //set result feature
            System.out.println("settaggio uso "+FeatureValidation);
            pack.setUsageFeature(FeatureValidation, 2);

            //**OPTIONAL: set fature usage**
            System.out.println("settaggio uso Ultedss");
            pack.setUsageFeature("ULTEDSS", 0);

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


        //retrival Strategy
        RetrivalStrategy RtvlStrtg = RetrivalStrategy.newRetrivalStrategy("knn"); //new knn();                         //fare la k-nn con limite kNeighbors
        //predispongo la classe per la k-nn e setto i parametri
        HashMap<String, String> paramRetrival = new HashMap<>(); paramRetrival.put("K_Nearest",String.valueOf(10));
        RtvlStrtg.setParameter(paramRetrival);


        //Validation Strategy
        ValidationStrategy VldtnStrtg = ValidationStrategy.newValidationStrategy("KFold"); // new KFold();
        HashMap<String, String> paramValidation = new HashMap<>(); paramValidation.put("Kiteration",String.valueOf(76));
        VldtnStrtg.setParameter(paramValidation);

        ValidationClassificationFoldsResults Matrixs = pack.ValidationForClassification(FeatureValidation,RtvlStrtg, VldtnStrtg, new MajorityVotingPesata());
        //MulticlassConfusionMatrix ConfusionMatt = Matrixs.getMulticlassConfusionMatrix(0);

        System.out.println("\n\n ================= Result ===============\n\n");

        System.out.println("Multiclass confusion matrix Result for "+FeatureValidation+ ":");
        System.out.println("using MajorityVoting" + ": ");

        //risultati generici
        //risultati generici
        System.out.println("Accuracy General: "+ Matrixs.getAverageAccuracy());
        System.out.println("Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationAccuracy());
        System.out.println("Weighted Accuracy: "+Matrixs.getAverageWeightedAccuracy());
        System.out.println("Weighted Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationWeightedAccuracy());
        System.out.println("Balanced Accuracy" + ": "+Matrixs.getAverageBalancedAccuracy());
        System.out.println("Balanced Accuracy Scarto quadratico medio: "+ Matrixs.getDeviationBalancedAccuracy());

        //risultati per classi
        for (String tmplabel : Matrixs.getAllClassLabel())
        {
            System.out.println("--------------------------------");
            System.out.println("per la label: "+tmplabel+"\n");

            System.out.println("Precision: "+ Matrixs.getAverageClassPrecision(tmplabel));
            System.out.println("Sensitivity: "+ Matrixs.getAverageClassRecall(tmplabel));
            System.out.println("F1 Score: "+Matrixs.getAverageClassF1Score(tmplabel));
        }

        //print matrix
        System.out.println("-----------------------------");
        System.out.println("print matrix confusion\n");

        /*
        int sizeMatrix = ConfusionMatt.getArrayListOfClassLabel().size();

        System.out.println(ConfusionMatt.getArrayListOfClassLabel().toString());
        for (int i = 0; i < sizeMatrix; i++)
        {
            for (int j = 0; j < sizeMatrix; j++)
            {
                System.out.print(ConfusionMatt.getMatrixCell(i, j)+" ");
            }
            System.out.println();
        }
        */


    }





}
