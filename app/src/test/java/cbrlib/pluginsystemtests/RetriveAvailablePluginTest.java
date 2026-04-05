package cbrlib.pluginsystemtests;

import cbrlib.metadata.Metadata;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * La classe `RetriveAvailablePluginTest` contiene test per verificare il corretto funzionamento
 * del sistema di plugin.
 *
 * <p> NOTA: Questa classe è esclusa dall'esecuzione dei test tramite configurazione Gradle.
 * Verificare il file build.gradle per i dettagli. Abilitarla solo se necessario. </p>
 *
 * <p> Per sbloccare l'esecuzione di questi test, rimuovere o commentare la seguente riga nel file build.gradle: </p>
 * <pre>
 * exclude '**\RetriveAvailablePluginTest.class'
 * </pre>
 * */
public class RetriveAvailablePluginTest {

    @Test
    void testMetadata()
    {
        ArrayList<String> metadataTypes =Metadata.getAllSupportedTypes();
        //System.out.println(metadataTypes);

        System.out.println(metadataTypes);

        assertTrue(metadataTypes.contains("stringa"));
        assertTrue(metadataTypes.contains("numero"));
        assertTrue(metadataTypes.contains("composito"));
    }


    @Test
    void testDistanceFunction()
    {
        ArrayList<String> DistanceFunctionTypes = FeatureDistanceFunction.getAllisLoadedTypes();

        assertTrue(DistanceFunctionTypes.contains("Levenshtein"));
    }


    @Test
    void testRetrivalStrategy()
    {
        ArrayList<String> RetrivalTypes = RetrivalStrategy.getAllSupportedTypes();
        //System.out.println(RetrivalTypes);

        assertTrue(RetrivalTypes.contains("knn"));
        assertTrue(RetrivalTypes.contains("RangeQuery"));

    }


    @Test
    void testValidationStrategy()
    {
        ArrayList<String> ValidationTypes = ValidationStrategy.getAllSupportedTypes();
        //System.out.println(ValidationTypes);

        assertTrue(ValidationTypes.contains("LeaveOneOut"));
        assertTrue(ValidationTypes.contains("KFold"));
        assertTrue(ValidationTypes.contains("RandomizeCrossValidation"));

    }


    @Test
    void testClassificationStrategy()
    {
        ArrayList<String> ClassificationTypes = Classification.getAllSupportedTypes();
        //System.out.println(ValidationTypes);

        assertTrue(ClassificationTypes.contains("Majority Voting"));
        assertTrue(ClassificationTypes.contains("Majority Voting pesato sulla distanza"));

    }

    @Test
    void testClassificationFilteredStrategy()
    {
        ArrayList<String> ClassificationTypes = Classification.getAllSupportedTypes(true);
        //System.out.println(ValidationTypes);

        assertTrue(ClassificationTypes.contains("Majority Voting"));
        assertTrue(ClassificationTypes.contains("Majority Voting pesato sulla distanza"));

    }


    @Test
    void testRegressionStrategy()
    {
        ArrayList<String> RegressionTypes = Regression.getAllSupportedTypes();
        //System.out.println(ValidationTypes);

        assertTrue(RegressionTypes.contains("Deviazione_Standard"));
        assertTrue(RegressionTypes.contains("Media_campionaria"));
        assertTrue(RegressionTypes.contains("Varianza_campionaria"));

    }

    @Test
    void testRegressionFilteredStrategy()
    {
        ArrayList<String> RegressionTypes = Regression.getAllSupportedTypes(true);
        //System.out.println(ValidationTypes);

        assertTrue(RegressionTypes.contains("Media_campionaria"));
        assertFalse(RegressionTypes.contains("Varianza_campionaria"));
    }




}
