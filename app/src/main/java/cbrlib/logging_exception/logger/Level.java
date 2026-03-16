package cbrlib.logging_exception.logger;

import java.util.ArrayList;

public enum Level {

    FATAL("FATAL"),
    ERROR("ERROR"),
    WARN("WARN"),
    INFO("INFO"),
    DEBUG("DEBUG");





    //per ogni tipo accettato ha questo
    public final String label;

    private Level(String label) {
        this.label = label;
    }


    /* ********************************
     *
     * STATIC METHODS
     *
     *********************************/
    public static ArrayList<String> getAllabel()
    {
        Level[] arr = Level.values();
        ArrayList<String> Allabel = new ArrayList<String>();

        for (Level type : arr)
        {
            Allabel.add(type.label);
        }

        return Allabel;
    }


}
