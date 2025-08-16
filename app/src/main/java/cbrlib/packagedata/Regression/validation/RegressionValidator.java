package cbrlib.packagedata.Regression.validation;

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


    public RegressionValidator()
    {
        this.ExpectedValue = new ArrayList<>();
        this.ActualValue = new ArrayList<>();
    }

    public void addPrevision(Double Expected, Double Actual)
    {



        this.ExpectedValue.add(Expected);
        this.ActualValue.add(Actual);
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

        double sommaQuadrati = 0.0;
        for (int i = 0; i < ActualValue.size(); i++)
        {
            double differenza = ActualValue.get(i) - ExpectedValue.get(i);
            sommaQuadrati += Math.pow(differenza, 2);
        }

        return Math.sqrt(sommaQuadrati / ActualValue.size());
    }




}

