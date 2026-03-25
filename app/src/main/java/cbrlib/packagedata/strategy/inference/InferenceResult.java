package cbrlib.packagedata.strategy.inference;

import java.util.HashMap;

//valore di raccomandazione
public class InferenceResult<T> {

    public enum CorrelationType
    {
        Result,
        High,
        Medium,
        Low
    }



    private final T result;
    private final HashMap<T, CorrelationType> CorrelationLevel;
    public final double AnalyzedPopulationInc;


    public InferenceResult(T result, HashMap<T, CorrelationType> CorrelationLevel, double AnalyzedPopulationInc)
    {
        this.result = result;
        this.CorrelationLevel = CorrelationLevel;
        this.AnalyzedPopulationInc = AnalyzedPopulationInc;
    }


    /**
     * return the result elaborated
     * @return
     */
    public T getResult()
    {
        return result;
    }

    /**
     Restituisce i livelli di correlazione associati al risultato.
     * Può restituire {@code null} se l'operazione che ha creato l'istanza
     * non supporta il calcolo della correlazione.
     *
     * @return mappa dei livelli di correlazione, oppure {@code null} se non disponibile
     */
    public HashMap<T, CorrelationType> getCorrelationLevel()
    {
        return CorrelationLevel;
    }

}


//  /\_/\
// ( o.o )
//  > ^ <
