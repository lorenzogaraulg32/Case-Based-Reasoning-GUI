package cbrlib.packagedata.strategy.inference;

import java.util.HashMap;

public class InferenceResult<T> {


    private final T result;
    private final HashMap<String, T> infoValue;
    public final Integer AnalyzedPopulationInc;

    /**
     * create empty Result
     */
    public InferenceResult()
    {
        this.result = null;
        this.infoValue = new HashMap<>();
        this.AnalyzedPopulationInc = 0;
    }

    /**
     * create
     */
    public InferenceResult(T result, Integer AnalyzedPopulationInc)
    {
        this.result = result;
        this.infoValue = new HashMap<>();
        this.AnalyzedPopulationInc = AnalyzedPopulationInc;
    }


    public InferenceResult(T result,
                           HashMap<String, T> infoResult,
                           Integer AnalyzedPopulationInc)
    {
        this.result = result;
        this.infoValue = infoResult;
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
    public HashMap<String, T> getCorrelationLevel()
    {
        return this.infoValue;
    }

}


//  /\_/\
// ( o.o )
//  > ^ <
