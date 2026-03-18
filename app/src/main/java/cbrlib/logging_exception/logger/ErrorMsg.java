package cbrlib.logging_exception.logger;

public class ErrorMsg {

    //add elm to record
    public static final String ERRORE_EXSISTING_ELM = "already exsisting elm force to add";
    

    public static final String ERRORE_NULL_FOLDER = "è un valore nullo";
    public static final String ERRORE_NON_FOLDER = "non è una cartella";

    //error while loading config file
    public static final String ERRORE_NOT_KEY = "Config key not present";
    public static final String ERRORE_NOT_TIPO = "Config tipo non esistente";
    public static final String ERRORE_NOT_OPZIONALE = "Config no boolean valore";
    public static final String ERRORE_KEY_NUMBER = "Config have strange number of key";


    // folder creation error
    public static final String ERRORE_CANT_CREATE_FOLDER = "errore non posso creare la cartella";

    //errore file CSV
    public static final String ERRORE_FILE_NON_CONFORME = "il file non ha l'header uguale al primo";
    public static final String ERRORE_FILE_NOT_FOUND = "file non trovato";
    public static final String ERRORE_NULL_VALUE = "è un valore nullo anche se richiesto";

    //range of CBRelement test
    public static final String ERRORE_OUT_OF_RANGE = "value not in range";
    public static final String ERRORE_OUT_OF_RANGEC = "some value not in range";


}
