package cbrlib.plugincomponentssystem.annotation.specification;

import java.util.ArrayList;

public enum DistanceFunctionType {

    //tipi accettati

    //nomefunzione("label corrispondente nel config file"),
    DEFAULT("default");



    /* ***************************************
     *
     * INSTANCE CLASS
     *
     *********************************/

    //per ogni tipo accettato ha questo
    public final String label;

    private DistanceFunctionType(String label) {
        this.label = label;
    }


    /* ********************************
     * 
     * STATIC METHODS
     * 
     *********************************/
    public static ArrayList<String> getAllabel()
    {
        DistanceFunctionType[] arr = DistanceFunctionType.values();
        ArrayList<String> Alllabel = new ArrayList<>();

        for (DistanceFunctionType type : arr)
        {
            Alllabel.add(type.label);
        }

        return Alllabel;
    }

}
