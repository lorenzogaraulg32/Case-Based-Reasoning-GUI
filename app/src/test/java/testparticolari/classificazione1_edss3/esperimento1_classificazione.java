package testparticolari.classificazione1_edss3;

import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.packagedata.strategy.strategyvalidation.ValidationStrategy;
import cbrlib.plugin_components.analyze_result.classificazione.MajorityVoting;
import cbrlib.plugin_components.strategyvalidation.KFold;
import cbrlib.plugin_components.strategyvalidation.LeaveOneOut;
import cbrlib.plugin_components.strategyvalidation.RandomizeCrossValidation;
import org.junit.jupiter.api.Test;
import testparticolari.skipTestParticolari;

import java.io.File;
import java.util.HashMap;


public class esperimento1_classificazione {

    @Test
    public void esperimento1() throws Exception
    {
        if (skipTestParticolari.skipTest == 1) //if specific file not present
        {   return; }


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.CSV");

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
            pack.setUsageFeature("edss4 (agg. 2015)", 0);

            System.out.println("settaggio uso Data edss4");
            pack.setUsageFeature("data edss4 (agg. 2015)", 0);

            System.out.println("settaggio Feature Usage completato");
        }
        catch (Exception e)
        {
            System.out.println("ATTENZIONE!! settaggio feature usage non andato a buon fine");
        }

        System.out.println("\n\n ================= Inference ===============\n\n");
        /* ------------------ Esperimento --------------------- */
                                //TARGET_EDSS3 , edss3 (agg. 2015)

        //Retrival Strategy


        //Validation Strategy
        String FeatureValidation = "TARGET_EDSS3";
        ValidationStrategy VldtnStrtg = new RandomizeCrossValidation();
        HashMap<String, String> param = new HashMap<String,String>(); param.put("testSetSize",String.valueOf(80));
        VldtnStrtg.setParameter(param);

        MulticlassConfusionMatrix  Matrix = pack.ValidationForClassification(FeatureValidation, VldtnStrtg,10, new MajorityVoting());

        System.out.println("Multiclass confusion matrix Result for "+FeatureValidation+ ":");
        System.out.println("using MajorityVoting" + ": ");

        //risultati generici
        System.out.println("Accuracy General: "+ Matrix.getAccuracy());
        System.out.println("Weighted Accuracy: "+Matrix.getWeightedAccuracy());
        System.out.println("Balanced Accuracy" + ": "+Matrix.getBalancedAccuracy());

        //risultati per classi
        for (String tmplabel : Matrix.getArrayListOfClassLabel())
        {
            System.out.println("--------------------------------");
            System.out.println("per la label: "+tmplabel+"\n");

            System.out.println("Precision: "+ Matrix.getClassPrecision(tmplabel));
            System.out.println("Sensitivity: "+ Matrix.getClassRecall(tmplabel));
            System.out.println("F1 Score: "+Matrix.getClassF1Score(tmplabel));
        }

        //print matrix
        System.out.println("-----------------------------");
        System.out.println("print matrix confusion\n");

        int sizeMatrix = Matrix.getArrayListOfClassLabel().size();

        System.out.println(Matrix.getArrayListOfClassLabel().toString());
        for (int i = 0; i < sizeMatrix; i++)
        {
            for (int j = 0; j < sizeMatrix; j++)
            {
                System.out.print(Matrix.getMatrixCell(i, j)+" ");
            }
            System.out.println();
        }


    }

    @Test
    public void esperimento2() throws Exception
    {
        if (skipTestParticolari.skipTest == 1) //if specific file not present
        {   return; }


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/v1/dataset_raw_cleaned.CSV");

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
                                    //TARGET_EDSS3 , edss3 (agg. 2015)
        String FeatureValidation = "TARGET_EDSS3";

        MulticlassConfusionMatrix  Matrix = pack.ValidationForClassification(FeatureValidation, new LeaveOneOut(),10, new MajorityVoting());


        System.out.println("Multiclass confusion matrix Result for "+FeatureValidation);
        System.out.println("using MajorityVotingPesata" + ": ");

        //risultati generici
        System.out.println("Accuracy General: "+ Matrix.getAccuracy());
        System.out.println("Weighted Accuracy: "+Matrix.getWeightedAccuracy());
        System.out.println("Balanced Accuracy" + ": "+Matrix.getBalancedAccuracy());

        //risultati per classi
        for (String tmplabel : Matrix.getArrayListOfClassLabel())
        {
            System.out.println("--------------------------------");
            System.out.println("per la label: "+tmplabel+"\n");

            System.out.println("Precision: "+ Matrix.getClassPrecision(tmplabel));
            System.out.println("Sensitivity: "+ Matrix.getClassRecall(tmplabel));
            System.out.println("F1 Score: "+Matrix.getClassF1Score(tmplabel));
        }

        //print matrix
        System.out.println("-----------------------------");
        System.out.println("print matrix confusion\n");

        int sizeMatrix = Matrix.getArrayListOfClassLabel().size();

        System.out.println(Matrix.getArrayListOfClassLabel().toString());
        for (int i = 0; i < sizeMatrix; i++)
        {
            for (int j = 0; j < sizeMatrix; j++)
            {
                System.out.print(Matrix.getMatrixCell(i, j)+" ");
            }
            System.out.println();
        }



    }



}
