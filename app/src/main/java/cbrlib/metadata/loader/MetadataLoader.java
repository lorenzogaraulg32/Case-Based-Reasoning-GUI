package cbrlib.metadata.loader;

import cbrlib.metadata.Metadata;

import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Hashtable;

//not in usage
public interface MetadataLoader {

    /**
     * questa funzione si occupa di caricare effettivamente i metadati
     *
     * @throws Exception solleva un Exception se rileva errori nel config file
     */
    public void loadConfig() throws Exception;

    /**
     * Se questa funzione non solleva errori allora è possibile fare la get dei config "getConfig()"
     *
     * @param first2Line questo vettore deve contenere esattamente DUE ArrayList di String:
     *      <ul>
     *          <li> ogni posizione del primo array list deve contenere il nome di una Feature</li>
     *          <li>ogni posizione del secondo array list deve contenere un valore di una Feature</li>
     *      </ul>
     */
    public void checkHeader(ArrayList<ArrayList<String>> first2Line) throws IllegalArgumentException, IOException;


    /**
     *
     * @return insieme dei config
     */
    Hashtable<String, Metadata> getConfig();


    /* *****************************
    *
    *   UTILITY FUNCTION
    *
    ********************************* */

    public Boolean isEmpty();

    public Boolean ContainsByName(String nomeElm);

    public void printElmConf(String name, PrintStream out);

    public void printAllConf(PrintStream out);

}
