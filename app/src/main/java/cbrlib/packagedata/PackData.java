package cbrlib.packagedata;

import java.io.PrintStream;
import java.util.*;

import cbrlib.caso.Case;
import cbrlib.caso.CaseResult;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.feature.Feature;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.validation.RegressionFold;
import cbrlib.packagedata.strategy.inference.Regression.validation.ValidationRegressionFoldsResults;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.packagedata.strategy.inference.classificazione.validation.ValidationClassificationFoldsResults;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import cbrlib.plugincomponentssystem.annotation.SupportedOperation;
import cbrlib.utils.Pair;

/**
 * Contenitore principale del dataset e della configurazione del motore CBR.
 * <p>
 * Gestisce:
 * - metadata delle feature
 * - uso delle feature nel calcolo della distanza e nel risultato
 * - dataset dei casi
 * - retrieval, inference e validation
 * </p>
 */
public class PackData {

    /**
     * Contiene i metadata per ogni feature
     */
    private final Hashtable<String, Metadata> metaData;

    /**
     * Questa table serve a decidere se il dato serve o no nel calcolo della distanza
     * o serve dopo valori possibili
     * <ul>
     *     <li> "0" (feature spenta) feature non vale per il calcolo della distanza o per la composizione del risultato</li>
     *     <li> "1" (feature costruzione caso) feature vale per il calcolo della distanza ma non per la composizione del risultato</li>
     *     <li> "2" (feature costruzione soluzione) feature non vale per il calcolo della distanza ma vale per la composizione del risultato</li>
     * </ul>
     */
    private final Hashtable<String, Integer> featureUsage;

    /**
     * Contiene tutti i nomi delle feature
     */
    private final ArrayList<String> nomiFeature;
    private final ArrayList<Case> dataset;

    /**
     * Crea una nuova struttura PackData.
     *
     * @param nomiFeature elenco ordinato dei nomi delle feature
     * @param metaData mappa dei metadata associati a ciascuna feature
     */
    public PackData(ArrayList<String> nomiFeature, Hashtable<String, Metadata> metaData) {
        this.metaData = metaData;
        this.nomiFeature = nomiFeature;

        this.dataset = new ArrayList<>();

        this.featureUsage = new Hashtable<>();
        for (String nomeFeature : nomiFeature)
        {
            if (this.metaData.get(nomeFeature) != null)
            {
                this.featureUsage.put(nomeFeature, 1);
            }
            else
            {
                this.featureUsage.put(nomeFeature, 0);
            }
        }

    }

    /* ************************************************
     *
     *  INPUT DATA PACKAGEDATA
     *
     ***************************************************/
    /**
     * Aggiunge direttamente un caso al dataset interno.
     *
     * @param record caso da aggiungere
     */
    public void addCase(Case record) {
        this.dataset.add(record);
    }

    /**
     * Imposta il livello di utilizzo di una feature.
     * Valori ammessi:
     * - 0 = feature spenta
     * - 1 = feature usata nel calcolo della distanza
     * - 2 = feature usata come risultato
     *
     * @param nomeFeature nome della feature da configurare
     * @param value valore di utilizzo da assegnare
     * @throws IllegalArgumentException se la feature non ha metadata o il valore non è valido
     */
    public void setUsageFeature(String nomeFeature, int value)
    {
        //check metadata Feature mancante
        if (this.metaData.get(nomeFeature) == null)
        {
            throw new IllegalArgumentException("la Feature non può essere usata metadata mancante");
        }

        //check range valori validi
        if (value > 2 || value < 0)
        {
            throw new IllegalArgumentException("il valore deve essere compreso tra 0 e 2");
        }

        //se è tutto ok allora

        this.featureUsage.put(nomeFeature, value);


    }


    /* ************************************************
     *
     *  UTILITY OUT DATA PACKAGEDATA
     *
     ***************************************************/
    /**
     * Restituisce l'elenco dei nomi delle feature.
     *
     * @return copia della lista dei nomi delle feature
     */
    public ArrayList<String> getNomiFeature()
    {
        return new ArrayList<>(this.nomiFeature);
    }


    /**
     * Restituisce una copia della mappa featureUsage.
     *
     * @return mappa con il livello di utilizzo di ogni feature
     * <ul>
     *      <li>String nome Feature</li>
     *      <li>Integer valore FeaturesUsage</li>
     * </ul>
     */
    public Hashtable<String, Integer> getAllFeaturesUsage()
    {
        return new Hashtable<>(this.featureUsage);
    }

    /**
     * Riporta tutte le feature al livello di utilizzo 1.
     * <p>
     * Questo significa che tutte le feature con metadata tornano attive
     * per il calcolo della distanza.
     * </p>
     */
    public void resetAllFeaturesUsage()
    {
        this.featureUsage.replaceAll((key, value) -> 1);
    }

    /**
     * Restituisce i metadata associati a una feature.
     *
     * @param nome nome della feature
     * @return metadata della feature, oppure null se assente
     */
    public Metadata getMetadataByNome(String nome)
    {
        return this.metaData.get(nome);
    }


    /**
     * Stampa un elemento del dataset.
     *
     * @param index indice del caso nel dataset
     * @param out stream di output su cui stampare
     * @deprecated usare metodi più strutturati di serializzazione o logging
     */
    @Deprecated
    public void printElementDataSet(int index, PrintStream out)
    {
        Case elm = this.dataset.get(index);
        elm.printAllFeature(out);
    }
    /**
     * Stampa tutto il database su output testuale.
     *
     * @param out stream di output su cui stampare
     * @deprecated metodo mantenuto per compatibilità
     */
    @Deprecated
    public void printAllDB(PrintStream out)
    {
        out.print("-------------------All db-----------------------------------\n");

        out.print(this.nomiFeature.toString()+"\n-----------------------------------------\n\n");

        for (Case elm : this.dataset)
        {
            //System.out.println(this.configElm.get(key));
            out.println(elm.toJsonObject());
        }

    }



    /* ************************************************
     *
     *  UTILITY EXTERNAL PACKAGEDATA
     *
     ***************************************************/


    /**
     * Converte una riga di valori in un oggetto Case.
     *
     * @param FeatureValue valori della riga CSV, nello stesso ordine di nomiFeature
     * @return caso costruito con tutte le feature
     * @throws IndexOutOfBoundsException se il numero di valori non coincide con nomiFeature
     */
    public Case newCase(String[] FeatureValue)
    {
        //System.out.println(Arrays.asList(lineCSV).toString());
        //System.out.println(Arrays.asList(lineCSV).get(1).isBlank()+" "+Arrays.asList(lineCSV).get(1).isEmpty());

        //System.out.println(Integer.toString(lineCSV.length) +" "+this.headerCSV.size());


        Case tmp = new Case();

        for (int i = 0; i < FeatureValue.length; i++)
        {
            String namePrt = this.nomiFeature.get(i);

            tmp.addFeature(namePrt, this.newFeature(namePrt, FeatureValue[i]));
        }


        return tmp;
    }

    /**
     * Crea una feature a partire dal suo nome e dal valore testuale.
     * <p>
     * Se esiste un metadata associato, usa la conversione specifica del metadata.
     * In caso contrario crea una FeatureString e registra un warning.
     * </p>
     * @param nomeFeature nome della feature
     * @param value valore testuale della feature
     * @return istanza di Feature correttamente wrappata
     */
    public Feature newFeature(String nomeFeature, String value)
    {
        Feature elm;
        Metadata config = null;

        try{
            config = this.metaData.get(nomeFeature);

        } catch (NullPointerException e)
        {
            System.err.println("ATTENZIONE!!! l'elemento: "+nomeFeature+" non ha un config");
        }

        //String selector = "nulla";
        if (config != null) //se il config di quell elemento esiste
        {
            elm = config.newCBRfeature(value);
        }
        else
        {
            Logger.writeLogsWarn("CBRValidator", "ATTENZIONE!!! l'elemento: "+nomeFeature+" non ha un config, non verra' contato nel calcolo delle distanze");

            System.err.println("ATTENZIONE!!! l'elemento: "+nomeFeature+" non ha un config, non verra' contato nel calcolo delle distanze");
            elm = new FeatureString(nomeFeature, value);

            //this.featureUsage.put(nomeFetaure,0);
        }

        return elm;
    }


    /* ************************************************
     *
     *  retrival OUTPUT PACKAGE DATA
     *
     ***************************************************/

    /**
     * Esegue la retrieval sul dataset usando la strategia passata.
     *
     * @param input caso di input
     * @param strategy strategia di retrieval
     * @return lista di coppie distanza/caso ordinata dalla strategia
     */
    public ArrayList<Pair<Double, Case>> getRetrivalResult(Case input, RetrivalStrategy strategy)
    {
        return strategy.calculateRetrivalResult(input, this.dataset, this.metaData, this.featureUsage);
    }

    /**
     * Converte il risultato della retrieval da Case a CaseResult.
     *
     * @param converting risultati della retrieval sotto forma di coppie distanza/caso
     * @return lista di CaseResult
     * @implNote non modifica l'ordine dei risultati
     */
    public ArrayList<CaseResult> fromCaseToCaseResult(ArrayList<Pair<Double, Case>> converting)
    {
        ArrayList<CaseResult> results = new ArrayList<>();

        //per ogni entity nel risultato
        for (Pair<Double, Case> elm : converting)
        {
            //converti l'oggetto in una entity result
            results.add( new CaseResult( elm.Right, this.featureUsage, elm.Left) );
        }


        return results;
    }


    /* ************************************************
     *
     *  STATISTIC OUTPUT OUTPUT PACKAGE DATA
     *
     ***************************************************/


    /* ************** Inference Zone ****************/

    /**
     * La applyClasOperators (o applyClassificationOperator)
     * Esegue più algoritmi di classificazione sulla stessa lista di CaseResult.
     *
     * @param caseResults casi da analizzare
     * @param nomeFeature nome della feature da inferire
     * @param algo_clf lista di algoritmi di classificazione
     * @return lista dei risultati di inferenza
     */
    public ArrayList<InferenceResult<String>> applyClasOperators(ArrayList<CaseResult> caseResults, String nomeFeature , ArrayList<Classification> algo_clf)
    {
        ArrayList<InferenceResult<String>> inferences = new ArrayList<>();
        for (Classification elm : algo_clf)
        {
            InferenceResult<String> result = this.applyClasOperator(false, caseResults, nomeFeature, elm);
            inferences.add(result);
        }
        return inferences;
    }

    /**
     * La applyClasOperator (o applyClassificationOperator)
     * Esegue un algoritmo di classificazione su una feature categorica.
     *
     * @param caseResults casi da analizzare
     * @param TargetFeature nome della feature da inferire
     * @param algo_clf algoritmo di classificazione da usare
     * @return risultato dell'inferenza
     * @throws IllegalArgumentException se la feature non ha metadata, non supporta la classificazione
     *                                  oppure non è una feature risultato quando richiesto
     */
    public InferenceResult<String> applyClasOperator(boolean onlyResultFeature , ArrayList<CaseResult> caseResults, String TargetFeature , Classification algo_clf)
    {
        //check compatibility with SupportedInference annotation
        Metadata config = this.metaData.get(TargetFeature);
        if (config == null)
        {
            Logger.writeLogsErr("PackData", "this Feature has no metadata");
            throw new IllegalArgumentException("this Feature has no metadata");
        }
        //check if feature is supported for classification
        else if ( !(Arrays.asList( config.getClass().getAnnotation(SupportedOperation.class).SupportedType() ).contains(OperationType.InferenceClassification)) )
        {
            Logger.writeLogsErr("PackData", "this Feature is not supported for Classification");

            //comment this line for bypass
            throw new IllegalArgumentException("this Feature is not supported for Classification");
        }
        //check if the Operator support inference
        else if ( !(algo_clf.getClass().getAnnotation(OperatorInfo.class).Inference()) )
        {
            Logger.writeLogsErr("PackData", "this Operation is not supported for Classification");

            //comment this line for bypass
            throw new IllegalArgumentException("this Operation is not supported for Classification");
        }

        //check if feature is a result feature, can bypassed
        if ( this.featureUsage.get(TargetFeature) == null || ( onlyResultFeature && this.featureUsage.get(TargetFeature) != 2 ) )
        {
            Logger.writeLogsErr("PackData", "this Feature is not a Result Feature");
            throw new IllegalArgumentException("this Feature is not a Result Feature");
        }

        return algo_clf.getResult(caseResults,this.metaData, TargetFeature);

    }


    /**
     * La applyRegOperators (o applyRegressionOperator)
     * Esegue più algoritmi di regressione sulla stessa lista di CaseResult.
     *
     * @param caseResults casi da analizzare
     * @param nomeFeature nome della feature da inferire
     * @param algo_clf lista di algoritmi di regressione
     * @return lista dei risultati di inferenza
     */
    public ArrayList<InferenceResult<Double>> applyRegOperators(ArrayList<CaseResult> caseResults, String nomeFeature , ArrayList<Regression> algo_clf)
    {
        ArrayList<InferenceResult<Double>> inferences = new ArrayList<>();
        for (Regression elm : algo_clf)
        {
            InferenceResult<Double> result = this.applyRegOperator(true, caseResults, nomeFeature, elm);
            inferences.add(result);
        }
        return inferences;
    }

    /**
     * La applyRegOperator (o applyRegressionOperator)
     * Esegue un algoritmo di regressione su una feature numerica.
     *
     * @param CaseResult casi da analizzare
     * @param TargetFeature nome della feature da inferire
     * @param regCalc algoritmo di regressione da usare
     * @return risultato dell'inferenza
     * @throws IllegalArgumentException se la feature non ha metadata, non supporta la regressione
     *                                  oppure non è una feature risultato quando richiesto
     */
    public InferenceResult<Double> applyRegOperator(boolean onlyResultFeature, ArrayList<CaseResult> CaseResult, String TargetFeature, Regression regCalc)
    {
        //check compatibility with SupportedInference annotation
        Metadata config = this.metaData.get(TargetFeature);
        if (config == null)
        {
            Logger.writeLogsErr("PackData", "this Feature has no metadata");
            throw new IllegalArgumentException("this Feature has no metadata");
        }
        else if ( !(Arrays.asList( config.getClass().getAnnotation(SupportedOperation.class).SupportedType() ).contains(OperationType.InferenceRegression)) )
        {
            Logger.writeLogsErr("PackData", "this Feature is not supported for Regression");

            //comment this line for bypass
            throw new IllegalArgumentException("this Feature is not supported for Regression");
        }
        //check if the Operator support inference
        else if ( !(regCalc.getClass().getAnnotation(OperatorInfo.class).Inference()) )
        {
            Logger.writeLogsErr("PackData", "this Operation is not supported for Regression");

            //comment this line for bypass
            throw new IllegalArgumentException("this Operation is not supported for Regression");
        }

        //check if feature is a result feature
        if ( this.featureUsage.get(TargetFeature) == null || ( onlyResultFeature && this.featureUsage.get(TargetFeature) != 2 ) )
        {
            Logger.writeLogsErr("PackData", "this Feature must be not null, or is not a Result Feature");
            throw new IllegalArgumentException("this Feature is not a Result Feature");
        }

        return regCalc.getResult(CaseResult, this.metaData, TargetFeature);

    }


    /* ***************************
    *
    * Validation Zone
    *
    ***************************** */

    /**
     * Esegue una validazione a fold per classificazione.
     *
     * @param nomeFeature nome della feature obiettivo
     * @param RtvlStrtg strategia di retrieval
     * @param strategy strategia di validazione
     * @param algo_clf algoritmo di classificazione
     * @return risultati aggregati della validazione
     * @throws IllegalArgumentException se la feature non è valida o non supporta la classificazione
     */
    public ValidationClassificationFoldsResults validationForClassification(String nomeFeature, RetrivalStrategy RtvlStrtg, ValidationStrategy strategy, Classification algo_clf)
    {
        //check compatibility with SupportedInference annotation
        Metadata config = this.metaData.get(nomeFeature);
        if (config == null)
        {
            Logger.writeLogsErr("PackData", "this Feature has no metadata");
            throw new IllegalArgumentException("this Feature has no metadata");
        }
        else if ( !(Arrays.asList( config.getClass().getAnnotation(SupportedOperation.class).SupportedType() ).contains(OperationType.ValidationClassification)) )
        {
            Logger.writeLogsErr("PackData", "this Feature is not supported for ValidationForClassification");

            //comment this line for bypass
            throw new IllegalArgumentException("this Feature is not supported for ValidationForClassification");
        }
        //check if the Operator support inference
        else if ( !(algo_clf.getClass().getAnnotation(OperatorInfo.class).Validation()) )
        {
            Logger.writeLogsErr("PackData", "this Operation is not supported for Classification");

            //comment this line for bypass
            throw new IllegalArgumentException("this Operation is not supported for Classification");
        }


        //istanzio il risultato e inizializzo la variabile MatrixTemp
        ValidationClassificationFoldsResults results = new ValidationClassificationFoldsResults();
        MulticlassConfusionMatrix MatrixTemp = new MulticlassConfusionMatrix(0,this.metaData.get(nomeFeature));

        int totalIterations = strategy.getTotalIterations(this.dataset.size());
        //per ogni caso nel dataset
        for (int i = 0; i < totalIterations; i++)
        {
            //estrarre un caso dal dataset
            //togliere il caso temporaneamente
            HashMap<Integer,Case> TestCaseSet = strategy.getTestSet(this.dataset, i);
            RtvlStrtg.setIgnoredCase(new ArrayList<>(TestCaseSet.keySet()));

            for (Case TestCase : TestCaseSet.values())
            {
                //fare la k-nn con limite 10, usando il caso estratto
                ArrayList<Pair<Double, Case>> knnResult = this.getRetrivalResult(TestCase,RtvlStrtg);

                //setFeature usage
                //this.setUsageFeature(nomeFeature, 2);

                //trasformare i casi-Vicini in caseResult
                ArrayList<CaseResult> ConvertedCase = fromCaseToCaseResult(knnResult);

                //eseguire la classificazione con l'algoritmo specificato
                String ClassificationResult = this.applyClasOperator(true,ConvertedCase, nomeFeature, algo_clf).getResult();

                MatrixTemp.addValue(TestCase.getFeature(nomeFeature).getValoreToString(),ClassificationResult);

            }


            if (strategy.isFoldEnd())
            {
                MatrixTemp.endInsertValue();
                results.addMulticlassConfusionMatrix(MatrixTemp);

                MatrixTemp = new MulticlassConfusionMatrix(i,this.metaData.get(nomeFeature));
            }
        }

        //ottenere una classe risultato
        assert(MatrixTemp != null) : "ERROR MatrixTemp Must be Not Null";
        return results;
    }


    /**
     * Esegue una validazione a fold per regressione.
     *
     * @param nomeFeature nome della feature obiettivo
     * @param RtvlStrtg strategia di retrieval
     * @param strategy strategia di validazione
     * @param regCalc algoritmo di regressione
     * @return risultati aggregati della validazione
     * @throws IllegalArgumentException se la feature non è valida o non supporta la regressione
     */
    public ValidationRegressionFoldsResults validationForRegression(String nomeFeature, RetrivalStrategy RtvlStrtg, ValidationStrategy strategy, Regression regCalc)
    {
        //check compatibility with SupportedInference annotation
        Metadata config = this.metaData.get(nomeFeature);
        if (config == null)
        {
            Logger.writeLogsErr("PackData", "this Feature has no metadata");
            throw new IllegalArgumentException("");
        }
        else if ( !(Arrays.asList( config.getClass().getAnnotation(SupportedOperation.class).SupportedType() ).contains(OperationType.ValidationRegression)) )
        {
            Logger.writeLogsErr("PackData", "this Feature is not supported for ValidationForRegression");

            //comment this line for bypass
            throw new IllegalArgumentException("this Feature is not supported for ValidationForRegression");
        }
        //check if the Operator support inference
        else if ( !(regCalc.getClass().getAnnotation(OperatorInfo.class).Validation() ) )
        {
            Logger.writeLogsErr("PackData", "this Operation is not supported for Regression");

            //comment this line for bypass
            throw new IllegalArgumentException("this Operation is not supported for Regression");
        }


        //istanzio il gestore dello scarto
        //istanzio il risultato e inizializzo la variabile MatrixTemp
        ValidationRegressionFoldsResults results = new ValidationRegressionFoldsResults();
        RegressionFold RegressionTemp = new RegressionFold(0);


        int totalIterations = strategy.getTotalIterations(this.dataset.size());
        //per ogni caso nel dataset
        for (int i = 0; i < totalIterations; i++)
        {
            //estrarre un caso dal dataset
            //togliere il caso temporaneamente
            HashMap<Integer,Case> TestCaseSet = strategy.getTestSet(this.dataset, i);
            RtvlStrtg.setIgnoredCase(new ArrayList<>(TestCaseSet.keySet()));

            for (Case TestCase : TestCaseSet.values())
            {
                //fare la k-nn con limite 10, usando il caso estratto
                ArrayList<Pair<Double, Case>> knnResult = this.getRetrivalResult(TestCase,RtvlStrtg);

                //setFeature usage
                //this.setUsageFeature(nomeFeature, 2);

                //trasformare i casi-Vicini in caseResult
                ArrayList<CaseResult> ConvertedCase = fromCaseToCaseResult(knnResult);

                //eseguire la Regressione con l'algoritmo specificato
                Double InferenceResult = this.applyRegOperator(true,ConvertedCase, nomeFeature, regCalc).getResult();

                // confrontare il risultato con il suo actuale
                Double RealValue = (Double) TestCase.getFeature(nomeFeature).getValore();

                //aggiungi il valore delle previsioni
                RegressionTemp.addPrevision(RealValue,InferenceResult);


            }

            if (strategy.isFoldEnd())
            {
                RegressionTemp.endInsertValue();
                results.addRegressionValidatorFold(RegressionTemp);

                RegressionTemp = new RegressionFold(i);
            }
        }


        //ottenere una classe risultato
        assert(RegressionTemp != null) : "ERROR MatrixTemp Must be Not Null";
        return results;

    }





    /* ************** Custom Composit Result Zone ****************/

    /**
     * Estrae per ogni CaseResult l'elenco ordinato delle feature risultato.
     *
     * @param caseResults lista dei casi da analizzare
     * @param FeatureNameOrder ogni posizione del vettore corrisponde il nome di una feature
     * @return per ogni CaseResult le feature ordinate
     * @implNote non modifica l'ordine, non controlla l'ordine di ArrayList CaseResult caseResults
     */
    public ArrayList<ArrayList<Feature>> risultatoComposto(ArrayList<CaseResult> caseResults, ArrayList<String> FeatureNameOrder )
    {
        ArrayList<ArrayList<Feature>> featureResultOrdinate = new ArrayList<>();

        for (CaseResult elm : caseResults)
        {
            featureResultOrdinate.add(elm.getResultInOrder(FeatureNameOrder));
        }

        return featureResultOrdinate;
    }

}

//  /\_/\
// ( o.o )
//  > ^ <