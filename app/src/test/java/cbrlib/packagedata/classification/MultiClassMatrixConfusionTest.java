package cbrlib.packagedata.classification;

import cbrlib.feature.Feature;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.distance.FeatureDistanceFunction;
import cbrlib.packagedata.strategy.inference.classificazione.validation.MulticlassConfusionMatrix;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MultiClassMatrixConfusionTest {

    private TestMetadata metadata;
    private MulticlassConfusionMatrix matrix;
    private ArrayList<Object> classes;

    // Implementazione di Metadata per i test
    private static class TestMetadata implements Metadata {
        private final ArrayList<Object> range;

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

        @Override
        public ArrayList<String> getCustomProprieta() {
            return null;
        }

        @Override
        public int setCustomProperty(HashMap<String, String> parameters) {
            return 0;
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
    public void setUp()
    {
        // Creazione di una implementazione concreta di Metadata
        classes = new ArrayList<>(Arrays.asList("A", "B", "C"));
        metadata = new TestMetadata(classes);

        // Creazione della matrice
        matrix = new MulticlassConfusionMatrix(0,metadata);
    }

    @Test
    public void testInitialization()
    {
        assertNotNull(matrix);
        assertEquals(3, matrix.getArrayListOfClassLabel().size());
        assertEquals(0, matrix.getPopulation());
    }

    @Test
    public void testInitializationWithInvalidType()
    {
        ArrayList<Object> invalidClasses = new ArrayList<>(Arrays.asList(1, 2, 3));
        TestMetadata invalidMetadata = new TestMetadata(invalidClasses);
        assertThrows(IllegalArgumentException.class, () -> new MulticlassConfusionMatrix(0,invalidMetadata));
    }

    @Test
    public void testAddValue()
    {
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
    public void testAddNullValues()
    {
        matrix.addValue(null, "A");
        matrix.addValue("A", null);
        assertEquals(0, matrix.getPopulation());
    }

    @Test
    public void testGetClassIndex()
    {
        assertEquals(0, matrix.getClassIndex("A"));
        assertEquals(1, matrix.getClassIndex("B"));
        assertEquals(2, matrix.getClassIndex("C"));
    }

    @Test
    public void testEndInsertValue()
    {
        assertTrue(matrix.endInsertValue());
    }

    @Test
    public void testAddValueAfterEnd()
    {
        matrix.endInsertValue();
        assertThrows(IllegalArgumentException.class, () -> matrix.addValue("A", "B"));

    }

    /* ********************** test confusion matrix behavior *************************** */
    private static final double EPS = 1e-9;

    // ===================== METRICHE SU MATRICE DI ESEMPIO =====================
    // Matrice 3x3 (Actual righe, Predicted colonne), popolazione = 20
    // A: [5,3,2] => 10
    // B: [1,4,0] => 5
    // C: [0,1,4] => 5
    // Prevalenze: A=0.5, B=0.25, C=0.25
    // Recall: A=0.5, B=0.8, C=0.8
    // Precision: A=5/6, B=4/8=0.5, C=4/6=2/3
    // Acc = 13/20=0.65, BA=(0.5+0.8+0.8)/3=0.7
    // WA = (1-0.5)*0.5 + (1-0.25)*0.8 + (1-0.25)*0.8 = 0.5*0.5 + 0.75*0.8 + 0.75*0.8 = 29/20 = 1.45

    private void fillSampleMatrix() {
        addMany("A","A",5);
        addMany("A","B",3);
        addMany("A","C",2);
        addMany("B","A",1);
        addMany("B","B",4);
        addMany("C","B",1);
        addMany("C","C",4);
        assertEquals(20, matrix.getPopulation());
    }

    private void addMany(String actual, String predicted, int times)
    {
        for (int i = 0; i < times; i++)
        {
            matrix.addValue(actual, predicted);
        }
    }
    private static void addMany(MulticlassConfusionMatrix m, String actual, String predicted, int times) {
        for (int i = 0; i < times; i++) {
            m.addValue(actual, predicted);
        }
    }

    @Test
    public void testAccuracyBalancedAndWeightedAccuracy()
    {
        fillSampleMatrix();

        // Accuracy
        assertEquals(13.0/20.0, matrix.getAccuracy(), EPS);

        // Balanced Accuracy = media delle recall
        assertEquals(0.7, matrix.getBalancedAccuracy(), EPS);

        // Weighted Accuracy (implementazione corrente: peso = 1 - prevalenza)
        double expectedWA = 0.5*0.5 + 0.75*0.8 + 0.75*0.8; // 1.45
        assertEquals(29.0/20.0, expectedWA, EPS);
        assertEquals(expectedWA, matrix.getWeightedAccuracy(), EPS);

        // Verifica che pesi favoriscano le classi meno popolose (B, C > A)
        // Prevalenze: A=0.5, B=0.25, C=0.25 -> pesi: A=0.5, B=0.75, C=0.75
        // Quindi contributi B e C > contributo A a parità di recall
        double contribA = 0.5 * 0.5;
        double contribB = 0.75 * 0.8;
        double contribC = 0.75 * 0.8;
        assertTrue(contribB > contribA);
        assertTrue(contribC > contribA);
    }

    @Test
    public void testPrevalence()
    {
        fillSampleMatrix();

        Map<String, Double> prev = matrix.getAllPrevalence();
        assertEquals(3, prev.size());
        double sumPrev = prev.values().stream().mapToDouble(Double::doubleValue).sum();
        assertEquals(1.0, sumPrev, EPS);

        assertEquals(0.5, prev.get("A"), EPS);
        assertEquals(0.25, prev.getOrDefault("B", -1.0), EPS);
        assertEquals(0.25, prev.getOrDefault("C", -1.0), EPS);
    }

    @Test
    public void testRecallAndPrecision()
    {
        fillSampleMatrix();

        // Recall
        assertEquals(0.5, matrix.getClassRecall("A"), EPS);
        assertEquals(0.8, matrix.getClassRecall("B"), EPS);
        assertEquals(0.8, matrix.getClassRecall("C"), EPS);

        Map<String, Double> allRecall = matrix.getAllRecall();
        assertEquals(0.5, allRecall.get("A"), EPS);
        assertEquals(0.8, allRecall.get("B"), EPS);
        assertEquals(0.8, allRecall.get("C"), EPS);

        // Precision
        assertEquals(5.0/6.0, matrix.getClassPrecision("A"), EPS);
        assertEquals(0.5,       matrix.getClassPrecision("B"), EPS);
        assertEquals(2.0/3.0,   matrix.getClassPrecision("C"), EPS);

        Map<String, Double> allPrec = matrix.getAllPrecision();
        assertEquals(5.0/6.0, allPrec.get("A"), EPS);
        assertEquals(0.5,     allPrec.get("B"), EPS);
        assertEquals(2.0/3.0, allPrec.get("C"), EPS);
    }

    @Test
    public void testFNRandF1()
    {
        fillSampleMatrix();

        // FNR = 1 - Recall
        assertEquals(0.5, matrix.getClassFNR("A"), EPS);
        assertEquals(0.2, matrix.getClassFNR("B"), EPS);
        assertEquals(0.2, matrix.getClassFNR("C"), EPS);

        // F1
        assertEquals(5.0/8.0,  matrix.getClassF1Score("A"), EPS); // 0.625
        assertEquals(8.0/13.0, matrix.getClassF1Score("B"), EPS); // ≈0.61538
        assertEquals(8.0/11.0, matrix.getClassF1Score("C"), EPS); // ≈0.72727
    }

    /*================================= Binary TEST ========================================*/

    @Test
    public void testBinaryMetrics()
    {
        // Classi binarie
        ArrayList<Object> binClasses = new ArrayList<>(Arrays.asList("P", "N"));
        TestMetadata binMeta = new TestMetadata(binClasses);
        MulticlassConfusionMatrix bin = new MulticlassConfusionMatrix(0,binMeta);

        // Matrice:
        // P: [7,3] => 10
        // N: [2,8] => 10
        // TP tot = 15, popolazione = 20
        addMany(bin, "P", "P", 7);
        addMany(bin, "P", "N", 3);
        addMany(bin, "N", "P", 2);
        addMany(bin, "N", "N", 8);

        assertEquals(20, bin.getPopulation());

        // Recall
        assertEquals(0.7, bin.getClassRecall("P"), EPS);
        assertEquals(0.8, bin.getClassRecall("N"), EPS);

        // Precision
        // colonna P: TP=7, FP=2 -> 7/9
        // colonna N: TP=8, FP=3 -> 8/11
        assertEquals(7.0/9.0,  bin.getClassPrecision("P"), EPS);
        assertEquals(8.0/11.0, bin.getClassPrecision("N"), EPS);

        // Prevalenze
        Map<String, Double> prev = bin.getAllPrevalence();
        assertEquals(0.5, prev.get("P"), EPS);
        assertEquals(0.5, prev.get("N"), EPS);

        // Accuracy
        assertEquals(15.0/20.0, bin.getAccuracy(), EPS);

        // Balanced Accuracy = media delle recall
        assertEquals((0.7 + 0.8) / 2.0, bin.getBalancedAccuracy(), EPS);

        // Weighted Accuracy (peso = 1 - prevalenza) -> qui = 0.5
        double expectedWA = 0.5 * 0.7 + 0.5 * 0.8; // 0.75
        assertEquals(expectedWA, bin.getWeightedAccuracy(), EPS);
    }

    @Test
    public void testMetricsFor2toNClasses()
    {
        // Verifica generale per n = 2..7 classi
        for (int n = 2; n <= 7; n++) {
            // Costruzione classi C0..C{n-1}
            ArrayList<Object> lbls = new ArrayList<>();
            for (int i = 0; i < n; i++) lbls.add("C" + i);

            TestMetadata nMeta = new TestMetadata(lbls);
            MulticlassConfusionMatrix m = new MulticlassConfusionMatrix(0,nMeta);

            // Costruiamo una matrice deterministica con:
            // per riga i: TP_i = i+1 sulla diagonale
            // e FN_i = i verso la classe (i+1) mod n
            // Popolazione risultante = somma_i (TP_i + FN_i) = somma_i (2i+1) = n^2
            for (int i = 0; i < n; i++) {
                String ci = "C" + i;
                String cnext = "C" + ((i + 1) % n);
                addMany(m, ci, ci, i + 1);   // TP_i
                addMany(m, ci, cnext, i);    // FN_i
            }

            // Popolazione
            assertEquals(n * n, m.getPopulation());

            // Accumulatori per expected
            double sumTP = 0.0;
            double sumRecalls = 0.0;
            double expectedWA = 0.0;

            for (int i = 0; i < n; i++)
            {
                String ci = "C" + i;

                // TP_i, P_i (prevalenza in conteggio)
                double TP_i = i + 1.0;
                double FN_i = i;                 // verso classe successiva
                double P_i = TP_i + FN_i;        // = 2i+1
                double recall_i = TP_i / P_i;

                // Precision: colonna i riceve TP_i + FN_{i-1}
                double FP_from_prev = (i == 0) ? (n - 1) : (i - 1);
                double precision_i = TP_i / (TP_i + FP_from_prev);

                // Verifiche su recall e precision
                assertEquals(recall_i, m.getClassRecall(ci), EPS);
                assertEquals(precision_i, m.getClassPrecision(ci), EPS);

                // Prevalenza
                double prevalence_i = P_i / (n * n);
                // Weighted Accuracy (implementazione corrente): (1 - prevalenza) * recall
                expectedWA += (1.0 - prevalence_i) * recall_i;

                sumTP += TP_i;
                sumRecalls += recall_i;
            }

            double expectedAccuracy = sumTP / (n * n);
            double expectedBA = sumRecalls / n;

            assertEquals(expectedAccuracy, m.getAccuracy(), EPS);
            assertEquals(expectedBA, m.getBalancedAccuracy(), EPS);
            assertEquals(expectedWA, m.getWeightedAccuracy(), EPS);

            // Controllo coerenza prevalenze: somma = 1
            Map<String, Double> allPrev = m.getAllPrevalence();
            double sumPrev = allPrev.values().stream().mapToDouble(Double::doubleValue).sum();
            assertEquals(1.0, sumPrev, EPS);
            assertEquals(n, allPrev.size());
        }
    }



}
