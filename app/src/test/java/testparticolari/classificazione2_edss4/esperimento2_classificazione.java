package testparticolari.classificazione2_edss4;

import cbrlib.Loader;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.plugin_components.analyze_result.classificazione.MajorityVoting;
import cbrlib.plugin_components.analyze_result.classificazione.MajorityVotingPesata;
import org.junit.jupiter.api.Test;
import testparticolari.skipTestParticolari;

import java.io.File;


public class esperimento2_classificazione {

    @Test
    public void esperimento1_edss4() throws Exception
    {
        if (skipTestParticolari.skipTest == 1) //if specific file not present
        {   return; }


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/MEGAFILESAS_POST_1994.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/MEGAFILESAS_SOLO_colonne_POST_1994V2.CSV");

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

            System.out.println("settaggio uso edss3");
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
        String FeatureValidation = "edss4 (agg. 2015)";

        MulticlassConfusionMatrix  Matrix = pack.ValidationForClassification(FeatureValidation, new MajorityVoting());

        System.out.println("Multiclass confusion matrix Result for "+FeatureValidation+ ":");

        //risultati generici
        System.out.println("Accuracy General: "+Matrix.getAccuracy().doubleValue());

        System.out.println("Weighted Accuracy: "+Matrix.getWeightedAccuracy());

        //risultati per classi
        for (String tmplabel : Matrix.getArrayListOfClassLabel())
        {
            System.out.println("--------------------------------");
            System.out.println("per la label: "+tmplabel+"\n");

            System.out.println("Precision: "+Matrix.getClassPrecision(tmplabel).doubleValue());
            System.out.println("Sensitivity: "+Matrix.getClassRecall(tmplabel).doubleValue());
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
    public void esperimento2_edss4() throws Exception
    {
        if (skipTestParticolari.skipTest == 1) //if specific file not present
        {   return; }


        /* ------------ LOAD DATA -------------------- */

        File configfile = new File("./src/test/java/testparticolari/adataset/MEGAFILESAS_POST_1994.json");
        File fileCS = new File("./src/test/java/testparticolari/adataset/MEGAFILESAS_SOLO_colonne_POST_1994V2.CSV");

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

            System.out.println("settaggio uso edss3");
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
        String FeatureValidation = "edss4 (agg. 2015)";

        MulticlassConfusionMatrix  Matrix = pack.ValidationForClassification(FeatureValidation, new MajorityVotingPesata());

        System.out.println("Multiclass confusion matrix Result for "+FeatureValidation+ ":");

        //risultati generici
        System.out.println("Accuracy General: "+Matrix.getAccuracy().doubleValue());

        System.out.println("Weighted Accuracy: "+Matrix.getWeightedAccuracy());

        //risultati per classi
        for (String tmplabel : Matrix.getArrayListOfClassLabel())
        {
            System.out.println("--------------------------------");
            System.out.println("per la label: "+tmplabel+"\n");

            System.out.println("Precision: "+Matrix.getClassPrecision(tmplabel).doubleValue());
            System.out.println("Sensitivity: "+Matrix.getClassRecall(tmplabel).doubleValue());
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
