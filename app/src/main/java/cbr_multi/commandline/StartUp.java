package cbr_multi.commandline;

import cbr_multi.gui.Gui;
import cbrlib.caso.CaseResult;
import cbrlib.caso.loader.CaseLoader;
import cbrlib.caso.loader.CaseLoaderCSV;
import cbrlib.logging.Logger;
import cbrlib.caso.Case;
import cbrlib.Loader;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.loader.MetadataLoader;
import cbrlib.metadata.loader.MetadataLoaderJson;
import cbrlib.packagedata.PackData;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import com.google.gson.JsonObject;

import java.io.*;
import java.util.ArrayList;
import java.util.Hashtable;

/*
public class StartUp {

    private Gui UserInterfaceGUI = new Gui();

    //da dove caricare i file
    private File configFile = null;
    private File CSVFile = null;

    //main dataset
    private PackData pack = null;
    private Case riferimentoDistanza = null;

    ArrayList<Case> nearCase = null;
    ArrayList<CaseResult> nearCaseResult = null;


    public boolean menuinit()
    {


        boolean exittriggered = false;
        while (true) {

            //TODO add set peso

            System.out.println("|============================================================|");
            System.out.println("|                   Scelte disponibili                       |");
            System.out.println("|                                                            |");
            System.out.println("|                  1. seleziona Config File                  |");
            System.out.println("|                  2. seleziona CSV File                     |");
            System.out.println("|                  3. Caricamento Dati                       |");
            System.out.println("|                  4. stampa dati caricati                   |");
            System.out.println("|         5. inserimento del paziente di riferimento         |");
            System.out.println("|             6. set funzione distanza feature               |");
            System.out.println("|                   7. set peso feature                      |");
            System.out.println("|      8. calcolo distanza dal paziente di riferimento       |");
            System.out.println("|                   9. set utilizzo feature                  |");
            System.out.println("|                   10. get casi risultato                   |");
            System.out.println("|                   11. calcolo regressione                  |");
            System.out.println("|                 12. calcolo classificazione                |");
            System.out.println("|                13. calcolo valoreDiConferma                |");
            System.out.println("|                    14. salva Metadati                      |");
            System.out.println("|                    20. pausa dataset                       |");
            System.out.println("|                    21. chiudi dataset                      |");
            System.out.println("|                                                            |");
            System.out.println("|                                                            |");
            System.out.println("|============================================================|");


            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            System.out.println("inserire uno dei valori sopra indicati ");
            System.out.print("inserisci la tua scelta: ");

            int scelta = -1;
            boolean sceltaNonValida = true;

            while (sceltaNonValida) {

                try
                {
                    scelta = Integer.parseInt(br.readLine());
                }
                catch (IOException | NumberFormatException e)
                {
                    System.out.println("scelta non valida");
                    Logger.writeLogsErr("StartUp", e.getLocalizedMessage());
                    continue;
                }

                if ( ( (scelta < 1) || (scelta > 14) )  && ( (scelta != 20) && (scelta!=21) ) ) {
                    System.out.println("scelta non valida");
                    Logger.writeLogsErr("StartUp", "scelta non valida");
                } else {
                    sceltaNonValida = false;
                }

            }

            switch (scelta)
            {
                case 1 -> {
                    System.out.println("scegli il tuo config file");
                    configFile = UserInterfaceGUI.opendialogfile();
                    System.out.println("file scelto: "+configFile);
                }

                case 2 -> {
                    System.out.println("scegli il tuo CSV file");
                    CSVFile = UserInterfaceGUI.opendialogfile();
                    System.out.println("file scelto: "+CSVFile);
                }

                case 3 -> {
                    this.pack = loadingData(CSVFile, configFile);
                    if (this.pack == null) {
                        System.out.println("ATTENZIONE pack dati non caricato correttamente");
                    }
                }

                case 4 -> {
                    System.out.println("-----------------Stampa dati caricati--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ stampaDati(this.pack); }
                }

                case 5 -> {
                    System.out.println("-----------------inserimento Paziente--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ this.riferimentoDistanza = inserimentoPaziente(this.pack); }
                }

                case 6 -> {
                    System.out.println("-----------------set peso feature--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ this.setPesoFeature(this.pack); }
                }

                case 7 -> {
                    System.out.println("-----------------set funzione feature--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ this.setDistanceFunctionFeature(this.pack); }
                }


                case 8 -> {
                    System.out.println("-----------------calcolo distanza--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ this.calcoloDistanza(this.pack); }
                }


                case 9 -> {
                    System.out.println("-----------------set utilizzo feature--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ this.setUtilizzoFeature(this.pack); }
                }

                case 10 -> {
                    System.out.println("-----------------get casi risultato--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ this.nearCaseResult = this.pack.fromCaseToCaseResult(this.nearCase); }
                }

                case 11 -> {
                    System.out.println("-----------------calcolo regressione--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ }
                }

                case 12 -> {
                    System.out.println("-----------------calcolo classificazione--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else{ this.classificazione(this.nearCase); }
                }

                case 13 -> {
                    System.out.println("-----------------calcolo valoreDiConferma--------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else
                    { //TODO ADD FUNCTION

                    }
                }

                case 14 -> {
                    System.out.println("-----------------salvataggio MetaDati------------------");
                    if (pack == null)
                    {
                        System.out.println("errore il i dati non sono stati caricati");
                    }
                    else
                    {
                        this.salvataggioMetadati(this.pack);
                    }

                }



                /*
                 *  exit options
                 */

                /*
                case 20 -> {
                    exittriggered = true;
                    System.out.println("dataset pausa");
                    return false;
                }

                case 21 -> {
                    exittriggered = true;
                    System.out.println("dataset chiuso");
                    return true;
                }
            }


        }

        //return false;
    }




    /* *********************************************************/
/*
    private PackData loadingData(File CSVFile, File configFile)
    {
        Loader loader = null;

        try {
            MetadataLoader metadataLoader = new MetadataLoaderJson(configFile);
            CaseLoader caseLoader = new CaseLoaderCSV(CSVFile);

            loader = new Loader(caseLoader,metadataLoader);
        }
        catch (FileNotFoundException e)
        {
            System.out.println("il CSV file è nullo");
            return null;
        }
        catch (Exception e)
        {
            System.out.println(e.getLocalizedMessage());
            return null;
        }


        try {
            return loader.getPackData();
        }
        catch (IllegalArgumentException e)
        {

            System.out.println(e.getClass().toString()+": "+e.getLocalizedMessage());
            return null;
        }
        catch (Exception e)
        {
            System.out.println("errore non specificato controllare i log");
            return null;
        }

        //return null;

    }

    private void stampaDati(PackData pack)
    {
        pack.printAllDB(System.out);
    }




    private Case inserimentoPaziente(PackData pack)
    {


        Case ent = new Case();

        for ( String featureNome: pack.getNomiFeature() )
        {
            boolean inputNonValido = true;

            BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
            while (inputNonValido)
            {
                System.out.println("inserire il valore per: "+ featureNome);
                System.out.print("inserisci la tua scelta: ");

                String value;
                try{
                    value = br.readLine();
                    ent.addFeature( featureNome, pack.newFeature(featureNome,value) );

                    inputNonValido = false;
                }
                catch (IOException e)
                {
                    System.out.println("il valore non è stato inserito correttamente");
                }
                catch (IllegalArgumentException e)
                {
                    System.out .println(e.getLocalizedMessage());
                }
            }
        }


        return ent;
    }


    private void calcoloDistanza(PackData pack)
    {
        if (this.riferimentoDistanza == null) //se l'Entity di riferimento non è stato caricato
        {
            System.out.println("errore il i dati non sono stati caricati");
            return;
        }


        this.nearCase = new ArrayList<Case>();
        try {
            this.nearCase.addAll( pack.retrivalKnn(this.riferimentoDistanza,20) );
        }
        catch (Exception e)
        {
            System.out.println("errore strano: "+ e.getLocalizedMessage());
        }

        System.out.println("paziente di riferimento: "+ this.riferimentoDistanza.toJsonObject().toString()+"\n\n");
        for (Case nearEntity: nearCase)
        {

            System.out.println(nearEntity.toJsonObject().toString()+ "    Distanza dall'elemento: "+nearEntity.DistanceFrom);
        }

    }

    private void setPesoFeature(PackData pack)
    {

        /* **************
         *  scelta della feature a cui cambiare peso
         *****************/

/*
        String scelta = this.sceltaGetnomeFeature(pack);

        /* **************
         *  set new peso
         *****************/                 /*
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        Metadata metadataChangePeso = pack.getMetadataByNome(scelta);
        if (metadataChangePeso == null)
        {
            Logger.writeLogsErr("StartUp", "ERRORE!!! questa feature non ha un metadata");
            return;
        }

        double newpeso = 1.0;
        boolean pesononvalido = true;

        while (pesononvalido) {
            System.out.println("scelta la feature: "+scelta+ " peso attuale: "+metadataChangePeso.getPeso());
            System.out.print("inserisci il nuovo peso: ");

            try
            {
                newpeso = Double.parseDouble(br.readLine());
            }
            catch (IOException | NumberFormatException e)
            {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", e.getLocalizedMessage());
                continue;
            }

            if ( newpeso < 0  ) {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", "scelta non valida");
            } else {
                pesononvalido = false;
            }

        }

        metadataChangePeso.setPeso(newpeso);


    }

    private void setUtilizzoFeature(PackData pack)
    {
        if (pack == null)
        {
            System.out.println("errore il i dati non sono stati caricati");
            return;
        }

        /* **************
         *  scelta della feature a cui cambiare l'utilizzo
         *****************/


     /*   String scelta = this.sceltaGetnomeFeature(pack);
        if (pack.getMetadataByNome(scelta) == null)
        {
            Logger.writeLogsErr("StartUp", "ERRORE!!! questa feature non ha un metadata");
            return;
        }

        /* **************
         *  set new utilizzo
         *****************/

      /*  Hashtable<String,Integer> currentUsageFeature = pack.getAllFeaturesUsage();
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        int newUtilizzo = 1;
        boolean pesononvalido = true;

        System.out.println("0 , nessun utilizzo");
        System.out.println("1 , utilizzo nel calcolo della distanza");
        System.out.println("2 , utilizzo dopo nell assembleaggio dati");

        while (pesononvalido) {
            System.out.println("scelta la feature: "+scelta+ " utilizzo attuale: "+currentUsageFeature.get(scelta) );
            System.out.print("inserisci il nuovo utilizzo: ");

            try
            {
                newUtilizzo = Integer.parseInt(br.readLine());
            }
            catch (IOException | NumberFormatException e)
            {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", e.getLocalizedMessage());
                continue;
            }

            if ( (newUtilizzo < 0) || (newUtilizzo > 2)  ) {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", "scelta non valida");
            } else {
                pesononvalido = false;
            }

        }

        pack.setUsageFeature(scelta, newUtilizzo);

    }


    private void setDistanceFunctionFeature(PackData pack)
    {

        if (pack == null)
        {
            System.out.println("errore il i dati non sono stati caricati");
            return;
        }

        String scelta = this.sceltaGetnomeFeature(pack);

        //controllo che il metadata esista
        if (pack.getMetadataByNome(scelta) == null)
        {
            //se non esiste è un errore
            Logger.writeLogsErr("StartUp", "ERRORE!!! questa feature non ha un metadata");
            return;
        }

        /* **************
         *  set new utilizzo
         *****************/

        //stampo tutte le funzioni disponibili
    /*    ArrayList<String> labelDistanceFunction = new ArrayList<>( LoaderPluginable.getComponents(PluginableType.FeatureDistanceFunction.label).keySet() );
        for (int i = 0; i < labelDistanceFunction.size(); i++)
        {
            System.out.println(i+". "+labelDistanceFunction.get(i));
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int newUtilizzo = 1;
        boolean pesononvalido = true;

        Metadata metaD = pack.getMetadataByNome(scelta);

        while (pesononvalido)
        {
            System.out.println("scelta la feature: "+ metaD.getName() + " utilizzo attuale: "+ metaD.getDistanceFncToString() );
            System.out.print("inserisci il nuovo utilizzo: ");

            try
            {
                newUtilizzo = Integer.parseInt(br.readLine());
            }
            catch (IOException | NumberFormatException e)
            {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", e.getLocalizedMessage());
                continue;
            }

            if ( (newUtilizzo < 0) || ( newUtilizzo > labelDistanceFunction.size() ) )
            {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", "scelta non valida");
            }
            else
            {
                pesononvalido = false;
            }

        }

        metaD.setDistanceFnc( labelDistanceFunction.get(newUtilizzo) );


    }

    /* **************************************
     *
     *  UTILITY class
     *
     ****************************************/

 /*   private String sceltaGetnomeFeature(PackData pack)
    {
        System.out.println("|============================================================|");
        System.out.println("|            Scelte Feature disponibili                      |");
        int i2 = 1;
        for (String elm : pack.getNomiFeature() )
        {
            System.out.println("|                  "+i2+". "+elm+"   dettagli:               |");
            if (pack.getMetadataByNome(elm) == null)
            {
                System.out.println("nessuna possibile modifica metadata mancante");
            }
            else
            {
                JsonObject metaD = pack.getMetadataByNome(elm).toJsonObject();
                metaD.addProperty("peso", pack.getMetadataByNome(elm).getPeso() );
                metaD.addProperty("featureUtilizzo", pack.getAllFeaturesUsage().get(elm) );

                //System.out.println( metaD.toString() );
                this.formattedPrintMetadata(metaD);
            }

            System.out.println("|                                                            |");
            i2++;
        }
        System.out.println("|                                                            |");
        System.out.println("|                                                            |");
        System.out.println("|============================================================|");



        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        int scelta = -1;
        boolean sceltaNonValida = true;

        System.out.println("inserire uno dei valori sopra indicati ");
        System.out.print("inserisci la tua scelta: ");


        while (sceltaNonValida) {

            try
            {
                scelta = Integer.parseInt(br.readLine());
            }
            catch (IOException | NumberFormatException e)
            {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", e.getLocalizedMessage());
                continue;
            }

            if ( ( (scelta < 0) || ( scelta > pack.getNomiFeature().size() ) )  )
            {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", "scelta non valida");
            } else {
                sceltaNonValida = false;
            }

        }

        return pack.getNomiFeature().get(scelta);
    }

    public void formattedPrintMetadata(JsonObject metadato)
    {
        ArrayList<String> keys = new ArrayList<>( metadato.keySet() );

        for (String key : keys) {
            System.out.print(key + ": " + metadato.get(key) + " ,");
        }
        System.out.print("\n");
    }

    //TODO refator to add the possibility to same metadata in a file
    private void salvataggioMetadati(PackData pack)
    {
        File salvaMetadati = configFile = UserInterfaceGUI.opendialogfile();


    }




















    /**
     *
     * @param nearCase
     */
  /*  private void classificazione(ArrayList<Case> nearCase) {
        //scelta metodo di calcolo
        System.out.println("|============================================================|");
        System.out.println("|            Scelte disponibili Calcolo                      |");
        System.out.println("|                                                            |");

        int i = 1;

        ArrayList<String> funzClassificazione = new ArrayList<>(LoaderPluginable.getComponents(PluginableType.ClassificationComponent.label).keySet());
        for (String elm : funzClassificazione)
        {
            System.out.println("|                  " + i + ". " + elm + "                  |");
            i++;
        }
        System.out.println("|                                                            |");
        System.out.println("|                                                            |");
        System.out.println("|============================================================|");


        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("inserire uno dei valori sopra indicati ");
        System.out.print("inserisci la tua scelta: ");

        int scelta = -1;
        boolean sceltaNonValida = true;

        while (sceltaNonValida) {

            try {
                scelta = Integer.parseInt(br.readLine());
            } catch (IOException | NumberFormatException e) {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", e.getLocalizedMessage());
                continue;
            }

            if (((scelta < 1) || (scelta > funzClassificazione.size()))) {
                System.out.println("scelta non valida");
                Logger.writeLogsErr("StartUp", "scelta non valida");
            } else {
                sceltaNonValida = false;
            }

        }


    }

}*/
