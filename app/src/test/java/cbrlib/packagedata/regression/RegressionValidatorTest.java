package cbrlib.packagedata.regression;

import cbrlib.packagedata.Regression.validation.RegressionValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RegressionValidatorTest {


    @Test
    void testSMEandRSME() {
        RegressionValidator validator = new RegressionValidator();
        validator.addPrevision(1.0, 2.0);
        validator.addPrevision(2.0, 2.0);
        validator.addPrevision(3.0, 4.0);

        // SME: ((2-1)^2 + (2-2)^2 + (4-3)^2) / 3 = (1 + 0 + 1) / 3 = 0.666...
        assertEquals(0.6667, validator.getResultSME(), 0.0001);

        // RSME: sqrt(0.6667) = 0.8165
        assertEquals(0.8165, validator.getResultRSME(), 0.0001);
    }

    @Test
    void testMAE() {
        RegressionValidator validator = new RegressionValidator();
        validator.addPrevision(1.0, 2.0);
        validator.addPrevision(2.0, 2.0);
        validator.addPrevision(3.0, 4.0);

        // MAE: (|2-1| + |2-2| + |4-3|) / 3 = (1 + 0 + 1) / 3 = 0.666...
        assertEquals(0.6667, validator.getResultMAE(), 0.0001);
    }

    @Test
    void testSampleVarianceAndStdDev() {
        RegressionValidator validator = new RegressionValidator();
        validator.addPrevision(1.0, 2.0);
        validator.addPrevision(2.0, 4.0);
        validator.addPrevision(3.0, 6.0);

        // Varianza attesa: 1.0, stddev: 1.0
        assertEquals(1.0, validator.getSampleVarianceExpected(), 0.0001);
        assertEquals(1.0, validator.getSampleStandardDeviationExpected(), 0.0001);

        // Varianza attuale: 4.0, stddev: 2.0
        assertEquals(4.0, validator.getSampleVarianceActual(), 0.0001);
        assertEquals(2.0, validator.getSampleStandardDeviationActual(), 0.0001);
    }

    @Test
    void testCovarianceAndCorrelation() {
        RegressionValidator validator = new RegressionValidator();
        validator.addPrevision(1.0, 2.0);
        validator.addPrevision(2.0, 4.0);
        validator.addPrevision(3.0, 6.0);

        // Covarianza: 2.0, correlazione: 1.0 (perfetta)
        assertEquals(2.0, validator.getCovarianceSampleVariance(), 0.0001);
        assertEquals(1.0, validator.getCoefficientOfCorrelation(), 0.0001);
    }

    @Test
    void testSingleElementVariance() {
        RegressionValidator validator = new RegressionValidator();
        validator.addPrevision(1.0, 2.0);

        // Varianza campionaria con un solo elemento: divisione per zero
        assertThrows(ArithmeticException.class, validator::getSampleVarianceExpected);
        assertThrows(ArithmeticException.class, validator::getSampleVarianceActual);
    }



}
