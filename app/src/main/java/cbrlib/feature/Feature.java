package cbrlib.feature;

import cbrlib.metadata.Metadata;
import org.jetbrains.annotations.ApiStatus;

import java.util.ArrayList;
import java.util.Objects;

public interface Feature {

    /**
     * @return nome dell'oggetto
     */
    public String getname();

    public Object getValore();

    public String getValoreToString();
    //public Object getNormalizedValore();


    public Double getDistance(Feature elm, Metadata medaD);


    /* **************************
     *
     * utility Validation Function
     *
     **************************** */

    /**
     * Questa funzione è diventata necessaria
     * per la validazione del dataset
     *
     * @return restituisce un vettore di Object ( Object deve implementare toString e equals )
     */
    public ArrayList<Object> getValoriToArray();


    @Override
    public boolean equals(Object obj);

    @Override
    public int hashCode();

}

