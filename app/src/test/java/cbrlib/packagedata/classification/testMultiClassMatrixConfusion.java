package cbrlib.packagedata.classification;

import cbrlib.feature.Feature;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import static org.junit.Assert.*;

public class testMultiClassMatrixConfusion {

    private TestMetadata metadata;
    private MulticlassConfusionMatrix matrix;
    private ArrayList<Object> classes;

    // Implementazione di Metadata per i test
    private static class TestMetadata implements Metadata {
        private ArrayList<Object> range;

        public TestMetadata(ArrayList<Object> range) {
            this.range = range;
        }

        @Override
        public ArrayList<Object> getRange() {
            return range;
        }

        @Override
        public String getRangeToString() {
            return "";
        }

        @Override
        public void setPeso(Double peso) {

        }

        @Override
        public Double getPeso() {
            return 0.0;
        }

        @Override
        public void setDistanceFnc(String func) {

        }

        @Override
        public FeatureDistanceFunction getDistanceFnc() {
            return null;
        }

        @Override
        public String getDistanceFncToString() {
            return "";
        }

        @Override
        public Feature newCBRfeature(String value) {
            return null;
        }

        @Override
        public JsonObject toJsonObject() {
            return null;
        }

        // Implementa altri metodi richiesti dall'interfaccia Metadata
        // con implementazioni di default se necessario
        @Override
        public String getName() {
            return "TestMetadata";
        }

        @Override
        public String getTipo() {
            return "";
        }

        @Override
        public Boolean opzionale() {
            return null;
        }

        @Override
        public Boolean setRange(String elm) {
            return null;
        }
    }

    @BeforeEach
    public void setUp() {
        // Creazione di una implementazione concreta di Metadata
        classes = new ArrayList<>(Arrays.asList("A", "B", "C"));
        metadata = new TestMetadata(classes);

        // Creazione della matrice
        matrix = new MulticlassConfusionMatrix(metadata);
    }

    @Test
    public void testInitialization() {
        assertNotNull(matrix);
        assertEquals(3, matrix.getArrayListOfClassLabel().size());
        assertEquals(0, matrix.getPopulation());
    }

    @Test
    public void testInitializationWithInvalidType() {
        ArrayList<Object> invalidClasses = new ArrayList<>(Arrays.asList(1, 2, 3));
        TestMetadata invalidMetadata = new TestMetadata(invalidClasses);
        assertThrows(IllegalArgumentException.class, () -> new MulticlassConfusionMatrix(invalidMetadata));
    }

    @Test
    public void testAddValue() {
        matrix.addValue("A", "A");
        assertEquals(1, matrix.getPopulation());
        assertEquals(1, matrix.getMatrixCell(0, 0));

        matrix.addValue("A", "B");
        assertEquals(2, matrix.getPopulation());
        assertEquals(1, matrix.getMatrixCell(0, 1));

        matrix.addValue("B", "C");
        assertEquals(3, matrix.getPopulation());
        assertEquals(1, matrix.getMatrixCell(1, 2));
    }

    @Test
    public void testAddNullValues() {
        matrix.addValue(null, "A");
        matrix.addValue("A", null);
        assertEquals(0, matrix.getPopulation());
    }

    @Test
    public void testGetClassIndex() {
        assertEquals(0, matrix.getClassIndex("A"));
        assertEquals(1, matrix.getClassIndex("B"));
        assertEquals(2, matrix.getClassIndex("C"));
    }

    @Test
    public void testEndInsertValue() {
        assertTrue(matrix.endInsertValue());
    }

    @Test
    public void testAddValueAfterEnd() {
        matrix.endInsertValue();
        assertThrows(IllegalArgumentException.class, () -> matrix.addValue("A", "B"));

    }

    @Test
    public void testCompleteMatrix() {
        // Crea una matrice di confusione con valori noti
        /*
            A B C
          A 5 2 1
          B 1 8 2
          C 2 0 4
        */
        matrix.addValue("A", "A"); // 5 volte
        matrix.addValue("A", "A");
        matrix.addValue("A", "A");
        matrix.addValue("A", "A");
        matrix.addValue("A", "A");
        matrix.addValue("A", "B"); // 2 volte
        matrix.addValue("A", "B");
        matrix.addValue("A", "C"); // 1 volta

        matrix.addValue("B", "A"); // 1 volta
        matrix.addValue("B", "B"); // 8 volte
        matrix.addValue("B", "B");
        matrix.addValue("B", "B");
        matrix.addValue("B", "B");
        matrix.addValue("B", "B");
        matrix.addValue("B", "B");
        matrix.addValue("B", "B");
        matrix.addValue("B", "B");
        matrix.addValue("B", "C"); // 2 volte
        matrix.addValue("B", "C");

        matrix.addValue("C", "A"); // 2 volte
        matrix.addValue("C", "A");
        matrix.addValue("C", "C"); // 4 volte
        matrix.addValue("C", "C");
        matrix.addValue("C", "C");
        matrix.addValue("C", "C");

        assertEquals(25, matrix.getPopulation());

        // Test precision
        assertEquals(0.625, matrix.getClassPrecision("A"), 0.001);
        assertEquals(0.8, matrix.getClassPrecision("B"), 0.001);
        assertEquals(0.571, matrix.getClassPrecision("C"), 0.001);

        // Test recall
        assertEquals(0.625, matrix.getClassRecall("A"), 0.001);
        assertEquals(0.727, matrix.getClassRecall("B"), 0.001);
        assertEquals(0.667, matrix.getClassRecall("C"), 0.001);

        // Test accuracy
        assertEquals(0.68, matrix.getAccuracy(), 0.001);

        // Test F1 score
        assertEquals(0.625, matrix.getClassF1Score("A"), 0.001);
        assertEquals(0.762, matrix.getClassF1Score("B"), 0.001);
        assertEquals(0.615, matrix.getClassF1Score("C"), 0.001);

        // Test prevalence
        assertEquals(0.32, matrix.getClassPrevalence("A"), 0.001);
        assertEquals(0.44, matrix.getClassPrevalence("B"), 0.001);
        assertEquals(0.24, matrix.getClassPrevalence("C"), 0.001);

        // Test FNR
        assertEquals(0.375, matrix.getClassFNR("A"), 0.001);
        assertEquals(0.273, matrix.getClassFNR("B"), 0.001);
        assertEquals(0.333, matrix.getClassFNR("C"), 0.001);
    }

    @Test
    public void testGetAllMethods() {
        // Popola la matrice
        matrix.addValue("A", "A");
        matrix.addValue("A", "B");
        matrix.addValue("B", "B");
        matrix.addValue("C", "C");

        // Testa i metodi getAll
        HashMap<String, Double> allPrecision = matrix.getAllPrecision();
        assertNotNull(allPrecision);
        assertEquals(3, allPrecision.size());
        assertTrue(allPrecision.containsKey("A"));

        HashMap<String, Double> allRecall = matrix.getAllRecall();
        assertNotNull(allRecall);
        assertEquals(3, allRecall.size());

        HashMap<String, Double> allPrevalence = matrix.getAllPrevalence();
        assertNotNull(allPrevalence);
        assertEquals(3, allPrevalence.size());
    }

    @Test
    public void testWeightedAccuracy() {
        // Popola la matrice
        matrix.addValue("A", "A");
        matrix.addValue("A", "B");
        matrix.addValue("B", "B");
        matrix.addValue("B", "B");
        matrix.addValue("C", "C");

        double weightedAccuracy = matrix.getWeightedAccuracy();
        System.out.println("weighted accuracy: "+weightedAccuracy);
        assertTrue(weightedAccuracy >= 0 && weightedAccuracy <= 1);
    }


    //----------------------------- Casi limite -----------------------------

    @Test
    public void testSingleClass() {
        MulticlassConfusionMatrix m = new MulticlassConfusionMatrix(
                new TestMetadata(new ArrayList<>(Arrays.asList("A"))));
        m.addValue("A", "A");
        m.addValue("A", "A");
        assertEquals(1.0, m.getAccuracy(), 0.001);
        assertEquals(1.0, m.getClassPrecision("A"), 0.001);
        assertEquals(1.0, m.getClassRecall("A"), 0.001);
    }

    @Test
    public void testPerfectPrediction() {
        MulticlassConfusionMatrix m = new MulticlassConfusionMatrix(
                new TestMetadata(new ArrayList<>(Arrays.asList("A", "B", "C"))));
        m.addValue("A", "A");
        m.addValue("B", "B");
        m.addValue("C", "C");
        assertEquals(1.0, m.getAccuracy(), 0.001);
        assertEquals(1.0, m.getClassF1Score("A"), 0.001);
    }

    @Test
    public void testZeroDenominatorCase() {
        MulticlassConfusionMatrix m = new MulticlassConfusionMatrix(
                new TestMetadata(new ArrayList<>(Arrays.asList("A", "B", "C"))));
        m.addValue("A", "A");
        m.addValue("C", "C");
        double precision = m.getClassPrecision("B");
        double recall = m.getClassRecall("B");
        assertTrue(Double.isNaN(precision) || precision == 0.0);
        assertTrue(Double.isNaN(recall) || recall == 0.0);
    }

    @Test
    public void testManyClassesMatrix() {
        ArrayList<Object> many = new ArrayList<>();
        for (char c = 'A'; c <= 'J'; c++) many.add(String.valueOf(c));
        MulticlassConfusionMatrix m = new MulticlassConfusionMatrix(new TestMetadata(many));
        m.addValue("A", "A");
        m.addValue("B", "C");
        m.addValue("E", "E");
        m.addValue("J", "A");
        assertEquals(4, m.getPopulation());
        assertEquals(0.5, m.getAccuracy(), 0.001);
    }

    @Test
    public void testEmptyMatrix() {
        MulticlassConfusionMatrix m = new MulticlassConfusionMatrix(
                new TestMetadata(new ArrayList<>(Arrays.asList("A", "B", "C"))));
        assertEquals(0, m.getPopulation());
        assertTrue(Double.isNaN(m.getAccuracy()) || m.getAccuracy() == 0.0);
    }


}
