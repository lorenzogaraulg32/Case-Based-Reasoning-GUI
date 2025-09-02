package cbrlib.packagedata.Regression.validation;

import org.apache.commons.lang3.math.Fraction;

import java.util.ArrayList;

/**
 * ATTENZIONE: solo per valori numerici
 *
 *  questa classe permette di validare
 *  il dataset dal punto di vista delle componenti della regressione
 *
 */
public class RegressionValidator {

    private ArrayList<Double> ExpectedValue;
    private ArrayList<Double> ActualValue;

    //calcoli

    //for X
    //media ExpectedValue
    private Double ExpectedSomma = 0.0;

    /** Varianza Campionaria
     * sommatoria (Xi)^2;
     */
    private Double ExpectedsumElv2 = 0.0;

    /* ****************************************** */

    //for Y

    //media ActualValue
    private Double ActualSomma = 0.0;


    /** Varianza Campionaria
     * sommatoria (Yi)^2;
     */
    private Double ActualsumElv2 = 0.0;

    /* ****************************************** */
    // for X and Y

    //coovarianz mid part
    /**
     * sommatoria (Xi * Yi);
     */
    private Double prodottoCoovarianza = 0.0;


    //utility
    //private int stopInsert = 0;

    /* **********************************************************************************/

    public RegressionValidator()
    {
        this.ExpectedValue = new ArrayList<>();
        this.ActualValue = new ArrayList<>();
    }

    public void addPrevision(Double Expected, Double Actual)
    {
        //add Expected Value
        this.ExpectedValue.add(Expected);

        //Utility for Expected later Calculus
        this.ExpectedSomma += Expected;
        this.ExpectedsumElv2 += Math.pow(Expected, 2);

        //add Actual Value
        this.ActualValue.add(Actual);

        //Utility for Actual later Calculus
        this.ActualSomma += Actual;
        this.ActualsumElv2 += Math.pow(Actual, 2);


        this.prodottoCoovarianza += Expected*Actual;
    }

    private Double getSampleMeanActual()
    {
        return this.ActualSomma /  this.ActualValue.size();
    }

    private Double  getSampleMeanExpected()
    {
        return this.ExpectedSomma /  this.ExpectedValue.size();
    }


    /**
     * questa funzione calcola lo scarto medio
     * @return scarto quadratico medio(SME)
     */
    public Double getResultSME()
    {
        if (ActualValue.size() != ExpectedValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }

        double sommaQuadrati = 0.0;
        for (int i = 0; i < ActualValue.size(); i++)
        {
            double differenza = ActualValue.get(i) - ExpectedValue.get(i);
            sommaQuadrati += Math.pow(differenza, 2);
        }

        return (sommaQuadrati / ActualValue.size());
    }


    /**
     * questa funzione calcola lo scarto quadratico medio
     * @return scarto quadratico medio(RSME)
     */
    public Double getResultRSME()
    {
        if (ActualValue.size() != ExpectedValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }


        return Math.sqrt(this.getResultSME());
    }

    /**
     * Questa funzione calcola il Mean Absolute Error (MAE)
     * @return MAE
     */
    public Double getResultMAE()
    {
        if (ActualValue.size() != ExpectedValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }

        double sommaAssoluti = 0.0;
        for (int i = 0; i < ActualValue.size(); i++)
        {
            double differenza = Math.abs(ActualValue.get(i) - ExpectedValue.get(i));
            sommaAssoluti += differenza;
        }

        return sommaAssoluti / ActualValue.size();
    }


    public Double getCovarianceSampleVariance()
    {
        if (ActualValue.size() != ExpectedValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }

        double initFraction = Fraction.getFraction(1, (this.ActualValue.size() - 1)).doubleValue();

        return initFraction * ( this.prodottoCoovarianza - (this.ActualValue.size() * this.getSampleMeanActual() * this.getSampleMeanExpected()));
    }

    public Double getSampleVarianceExpected()
    {
        double initFraction = Fraction.getFraction(1, (this.ExpectedValue.size() - 1)).doubleValue();

        return initFraction * ( this.ExpectedsumElv2 - (this.ExpectedValue.size() * Math.pow(this.getSampleMeanExpected(),2) ));
    }

    public Double getSampleVarianceActual()
    {
        double initFraction = Fraction.getFraction(1, (this.ActualValue.size() - 1)).doubleValue();

        return initFraction * ( this.ActualsumElv2 - (this.ActualValue.size() * Math.pow(this.getSampleMeanActual(),2) ));
    }

    public Double getSampleStandardDeviationExpected()
    {
        return Math.sqrt(this.getSampleVarianceExpected());
    }

    public Double getSampleStandardDeviationActual()
    {
        return Math.sqrt(this.getSampleVarianceActual());
    }

    public Double getCoefficientOfCorrelation()
    {
        return this.getCovarianceSampleVariance() / (this.getSampleStandardDeviationActual() *  this.getSampleStandardDeviationExpected());
    }



}

