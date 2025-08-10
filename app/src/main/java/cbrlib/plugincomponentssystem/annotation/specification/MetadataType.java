package cbrlib.plugincomponentssystem.annotation.specification;

import java.util.ArrayList;

public enum MetadataType {

    //tipi accettati
    CBRELMSTRING("stringa"),
    CBRELMDOUBLE("numero"),
    CBRELMCOMPOSIT("composito");


    /* ***************************************
     * 
     * INSTANCE CLASS
     * 
     *********************************/

    //per ogni tipo accettato ha questo
    public final String label;

    private MetadataType(String label) {
        this.label = label;
    }


    /* ********************************
     * 
     * STATIC METHODS
     * 
     *********************************/
    public static ArrayList<String> getAllabel()
    {
        MetadataType[] arr = MetadataType.values();
        ArrayList<String> Alllabel = new ArrayList<String>();

        for (MetadataType type : arr)
        {
            Alllabel.add(type.label);
        }

        return Alllabel;
    }

}
