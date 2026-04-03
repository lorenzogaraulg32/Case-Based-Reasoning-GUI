package cbrlib.plugincomponentssystem.annotation.specification;

import cbrlib.metadata.default_type.MetadataString;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;

import java.util.ArrayList;

public enum DefaultLabel {

    //tipi accettati

    //nomefunzione("label corrispondente nel config file"),
    DEFAULT("default"),
    DEFAULTMETADATA(MetadataString.class.getAnnotation(PluginableItem.class).commonName());



    /* ***************************************
     *
     * INSTANCE CLASS
     *
     *********************************/

    //per ogni tipo accettato ha questo
    public final String label;

    private DefaultLabel(String label) {
        this.label = label;
    }


    /* ********************************
     * 
     * STATIC METHODS
     * 
     *********************************/
    public static ArrayList<String> getAllabel()
    {
        DefaultLabel[] arr = DefaultLabel.values();
        ArrayList<String> Alllabel = new ArrayList<>();

        for (DefaultLabel type : arr)
        {
            Alllabel.add(type.label);
        }

        return Alllabel;
    }

}
