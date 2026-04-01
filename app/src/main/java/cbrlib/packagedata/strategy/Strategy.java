package cbrlib.packagedata.strategy;

import java.util.ArrayList;
import java.util.HashMap;

public abstract class Strategy {

    protected boolean RequireParametersSet;


    protected Strategy()
    {
        RequireParametersSet=false;
    }

    /**
     * Restituisce i parametri richiesti dalla strategia.
     *
     * @return Una lista di stringhe che rappresentano i parametri richiesti.
     */
    public abstract ArrayList<String> getParameter();

    /**
     * Imposta i parametri per la strategia.
     *
     * @param parameters una {@link java.util.HashMap} che associa i nomi dei parametri ai loro valori.
     *                    Non deve essere {@code null}. <br>Le chiavi (nomi) e i valori all'interno
     *                    non devono essere {@code null}.
     * @throws IllegalArgumentException se manca un parametro richiesto o se un valore non è valido.
     */
    public void setParameter(HashMap<String, String> parameters) {this.RequireParametersSet = true;}

}
