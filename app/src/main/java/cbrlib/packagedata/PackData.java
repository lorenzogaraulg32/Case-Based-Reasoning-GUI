package cbrlib.packagedata;

import java.io.PrintStream;
import java.util.*;

import cbrlib.caso.Case;
import cbrlib.caso.CaseResult;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.feature.Feature;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.Regression.validation.RegressionFold;
import cbrlib.packagedata.Regression.validation.ValidationRegressionFoldsResults;
import cbrlib.packagedata.classificazione.Classification;
import cbrlib.packagedata.Regression.Regression;
import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.packagedata.classificazione.validation.ValidationClassificationFoldsResults;
import cbrlib.packagedata.strategy.strategyretrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.strategyvalidation.ValidationStrategy;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import cbrlib.plugincomponentssystem.annotation.SupportedOperation;
import cbrlib.utils.Pair;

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
     * @param metaData meta dati per le varie feature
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
    public void addCase(Case record) {
        this.dataset.add(record);
    }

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
    public ArrayList<String> getNomiFeature()
    {
        return new ArrayList<>(this.nomiFeature);
    }

    /**
     *
     * @return Hashtable <ul>
     *                      <li>String nome Feature</li>
     *                      <li>Integer valore FeaturesUsage</li>
     *                  </ul>
     */
    public Hashtable<String, Integer> getAllFeaturesUsage()
    {
        return new Hashtable<>(this.featureUsage);
    }

    public void resetAllFeaturesUsage()
    {
        this.featureUsage.replaceAll((key, value) -> 1);
    }

    public Metadata getMetadataByNome(String nome)
    {
        return this.metaData.get(nome);
    }


    //print item
    @Deprecated
    public void printElementDataSet(int index, PrintStream out)
    {
        Case elm = this.dataset.get(index);
        elm.printAllFeature(out);
    }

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
     * <p>From array of string convert to CBRRecordDB</p>
     * @param FeatureValue linea del file CSV
     * @return CBRRecordDB
     * @apiNote is better use newFeature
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
     *
     * @param nomeFeature nome della feature
     * @param value valore della feature
     * @return CBRfeature, wrappato da un tipo accettato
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

    public ArrayList<Pair<Double, Case>> getRetrivalResult(Case input, RetrivalStrategy strategy)
    {
        return strategy.CalculateRetrivalResult(input, this.dataset, this.metaData, this.featureUsage);
    }

    /**
     * Conversione da Case a CaseResult
     * @param converting casi da convertire
     * @return ArrayList<CaseResult>
     * @implNote non modifica l'ordine, non controlla l'ordine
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


    /* ************** Regression Zone ****************/

    /**
     *
     * @param CaseResult array of RetrivalSet
     * @param nomeFeature is a String this name is the name of the feature to analyze (must be Double type)
     * @param regCalc which method this function needs to use to calcolate the resutl
     * @return the result from regression
     */
    public Double RegressionValue(ArrayList<CaseResult> CaseResult, String nomeFeature, Regression regCalc)
    {
        //check compatibility with SupportedInference annotation
        Metadata config = this.metaData.get(nomeFeature);
        if (config == null)
        {
            Logger.writeLogsErr("PackData", "this Feature has no metadata");
            throw new IllegalArgumentException("");
        }
        else if ( !(Arrays.asList( config.getClass().getAnnotation(SupportedOperation.class).SupportedType() ).contains(OperationType.InferenceRegression)) )
        {
            Logger.writeLogsErr("PackData", "this Feature is not supported for Regression");

            //comment this line for bypass
            throw new IllegalArgumentException("this Feature is not supported for Regression");
        }

        //check if feature is a result feature
        if (this.featureUsage.get(nomeFeature) == null || this.featureUsage.get(nomeFeature) != 2)
        {
            Logger.writeLogsErr("PackData", "this Feature is not a Result Feature");
            throw new IllegalArgumentException("this Feature is not a Result Feature");
        }

        ArrayList<Double> numElm = new ArrayList<>();
        //per ogni caso risultato
        for (CaseResult casoR : CaseResult)
        {
            //get Feature target
            Object FtrValue = casoR.getFeature(nomeFeature).getValore();

            //if is not null
            if (FtrValue != null)
            {
                //need to be Double type or error
                if ( !(FtrValue instanceof Double) )
                {
                    throw new IllegalArgumentException("no Double value");
                }

                numElm.add( (Double) FtrValue );
            }
            //else FtrValue is null ignore

        }

        return regCalc.Calcolate(numElm);
    }


    public ValidationRegressionFoldsResults ValidationForRegression(String nomeFeature, RetrivalStrategy RtvlStrtg, ValidationStrategy strategy, Regression algo_clf)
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
                Double InferenceResult = this.RegressionValue(ConvertedCase, nomeFeature, algo_clf);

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




    /* ************** Classification Zone ****************/



    /**
     * La classificazione può essere usata solo per valori categorici
     * @param caseResults insieme di casi da valutare
     * @param nomeFeature quale feature è da valutare
     * @return il valore toString che compare più volte
     */
    public String ClassificationValue(ArrayList<CaseResult> caseResults, String nomeFeature , Classification algo_clf )
    {
        //check compatibility with SupportedInference annotation
        Metadata config = this.metaData.get(nomeFeature);
        if (config == null)
        {
            Logger.writeLogsErr("PackData", "this Feature has no metadata");
            throw new IllegalArgumentException("this Feature has no metadata");
        }
        else if ( !(Arrays.asList( config.getClass().getAnnotation(SupportedOperation.class).SupportedType() ).contains(OperationType.InferenceClassification)) )
        {
            Logger.writeLogsErr("PackData", "this Feature is not supported for Classification");

            //comment this line for bypass
            throw new IllegalArgumentException("this Feature is not supported for Classification");
        }

        //check if feature is a result feature
        Boolean ciao = this.featureUsage.get(nomeFeature) == 2;
        if (this.featureUsage.get(nomeFeature) != 2)
        {
            Logger.writeLogsErr("PackData", "this Feature is not a Result Feature");
            throw new IllegalArgumentException("this Feature is not a Result Feature");
        }

        algo_clf.load(caseResults,nomeFeature);
        return algo_clf.calcolate();
    }

    public ValidationClassificationFoldsResults ValidationForClassification(String nomeFeature, RetrivalStrategy RtvlStrtg, ValidationStrategy strategy, Classification algo_clf)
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
                String ClassificationResult = this.ClassificationValue(ConvertedCase, nomeFeature, algo_clf);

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


    /* ************** Custom Composit Result Zone ****************/

    /**
     * @param caseResults array del retrivalSet convertito
     * @param FeatureNameOrder ogni posizione del vettore corrisponde il nome di una feature
     * @return per ogni CaseResult le feature ordinate
     * @implNote non modifica l'ordine, non controlla l'ordine di ArrayList CaseResult caseResults
     */
    public ArrayList<ArrayList<Feature>> RisultatoComposto(ArrayList<CaseResult> caseResults, ArrayList<String> FeatureNameOrder )
    {
        ArrayList<ArrayList<Feature>> featureResultOrdinate = new ArrayList<>();

        for (CaseResult elm : caseResults)
        {
            featureResultOrdinate.add(elm.getResultInOrder(FeatureNameOrder));
        }

        return featureResultOrdinate;
    }

}
