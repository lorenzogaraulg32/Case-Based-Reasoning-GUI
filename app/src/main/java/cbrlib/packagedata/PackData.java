package cbrlib.packagedata;

import java.io.PrintStream;
import java.util.*;

import cbrlib.caso.Case;
import cbrlib.caso.CaseResult;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.feature.Feature;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.Regression.validation.RegressionValidator;
import cbrlib.packagedata.classificazione.Classification;
import cbrlib.packagedata.Regression.Regression;
import cbrlib.packagedata.classificazione.validation.ConfusionMatrix;
import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

public class PackData {

    /**
     * Contiene i metadata per ogni feature
     */
    private final Hashtable<String, Metadata> metaData;

    /**
     * Questa table serve a decidere se il dato serve o no nel calcolo della distanza
     * o serve dopo valori possibili
     * <ul>
     *     <li> "0" feature non vale per il calcolo della distanza o per la composizione del risultato</li>
     *     <li> "1" feature vale per il calcolo della distanza ma non per la composizione del risultato</li>
     *     <li> "2" feature non vale per il calcolo della distanza ma vale per la composizione del risultato</li>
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
        return new ArrayList<String>(this.nomiFeature);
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
        return new Hashtable<String,Integer>(this.featureUsage);
    }

    public Metadata getMetadataByNome(String nome)
    {
        return this.metaData.get(nome);
    }


    //print item
    public void printElementDataSet(int index, PrintStream out)
    {
        Case elm = this.dataset.get(index);
        elm.printAllFeature(out);
    }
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
     * @throws Exception t
     * @apiNote is better use newFeature
     */
    public Case newCase(String[] FeatureValue) throws Exception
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
     * @param nomeFetaure nome della feature
     * @param value valore della feature
     * @return CBRfeature, wrappato da un tipo accettato
     */
    public Feature newFeature(String nomeFetaure, String value)
    {
        Feature elm;
        Metadata config = null;

        try{
            config = this.metaData.get(nomeFetaure);

        } catch (NullPointerException e)
        {
            System.err.println("ATTENZIONE!!! l'elemento: "+nomeFetaure+" non ha un config");
        }

        //String selector = "nulla";
        if (config != null) //se il config di quell elemento esiste
        {
            elm = config.newCBRfeature(value);
        }
        else
        {
            Logger.writeLogsWarn("CBRValidator", "ATTENZIONE!!! l'elemento: "+nomeFetaure+" non ha un config, non verra' contato nel calcolo delle distanze");

            System.err.println("ATTENZIONE!!! l'elemento: "+nomeFetaure+" non ha un config, non verra' contato nel calcolo delle distanze");
            elm = new FeatureString(nomeFetaure, value);

            //this.featureUsage.put(nomeFetaure,0);
        }

        return elm;
    }


    /* ************************************************
     *
     *  retrivalKnn OUTPUT PACKAGE DATA
     *
     ***************************************************/

    /**
     * @param input CSVrecord dalla quale calcolare la distanza
     * @param k     partendo da quello più vicino quanti record prendere
     * @return k entity meno distanti dalla input Entity
     */
    public ArrayList<Case> retrivalKnn(Case input, int k)
    {
        if (k <= 0) return new ArrayList<>();

        ArrayList<Case> retirnvalSet = new ArrayList<Case>();

        //per ogni entity
        for (Case rcd : dataset)
        {
            //calcolo la distanza dal riferimento
            rcd.DistanceFrom = rcd.getDistance(input, this.metaData, this.featureUsage);

            //lo aggiungo al retrival set
            retirnvalSet.add(rcd);

            // sorto gli elementi
            retirnvalSet.sort(Case::compareTo);

            //se entity va a superare (k-1)+1 elementi
            if (retirnvalSet.size() > k)
            {
                //rimuovo l'ultimo
                retirnvalSet.remove(k);

            }
        }

        return retirnvalSet;

    }

    /**
     * @param input       CSVrecord dalla quale calcolare la distanza
     * @param maxDistance tutti i record con distanza minore di questo
     * @return i n elementi che non superano la distanza maxDistance, dall' Entity input
     */
    public ArrayList<Case> retrivalBythisMax(Case input, Double maxDistance)
    {
        ArrayList<Case> retirnvalSet = new ArrayList<Case>();

        //per ogni entity
        for (Case rcd : dataset)
        {
            //calcolo la distanza dal riferimento
            rcd.DistanceFrom = rcd.getDistance(input, this.metaData, this.featureUsage);

            //se entity è minore o uguale alla distanza massima
            if (rcd.DistanceFrom <= maxDistance) {
                //lo aggiungo al retrival set
                retirnvalSet.add(rcd);

                // sorto gli elementi
                retirnvalSet.sort(Case::compareTo);
            }
        }

        return retirnvalSet;

    }


    /**
     * Conversione da Case a CaseResult
     * @param converting casi da convertire
     * @return ArrayList<CaseResult>
     * @implNote non modifica l'ordine, non controlla l'ordine
     */
    public ArrayList<CaseResult> fromCaseToCaseResult(ArrayList<Case> converting)
    {
        ArrayList<CaseResult> results = new ArrayList<>();

        //per ogni entity nel risultato
        for (Case elm : converting)
        {
            //converti l'oggetto in una entity result
            results.add( new CaseResult( elm , this.featureUsage, elm.DistanceFrom ) );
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
     * @param CaseResult array of near case
     * @param nomeFeature is a String this name is the name of the feature to analyze (must be Double type)
     * @param regCalc which method this function need to use to calcolate the resutl
     * @return the result from regression
     */
    public Double RegressionValue(ArrayList<CaseResult> CaseResult, String nomeFeature, Regression regCalc)
    {

        ArrayList<Double> numElm = new ArrayList<Double>();

        //(syso da commentare) separare i casi
        System.out.println("--------------------------------------------");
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

                //(syso da commentare) stampa valore del caso
                System.out.println(FtrValue);
                numElm.add( (Double) FtrValue );
            }
            //else FtrValue is null ignore

        }

        Double result = regCalc.Calcolate(numElm);
        //(syso da commentare) stampa valore del caso
        System.out.println("resutl: "+result);

        return result;
    }


    public RegressionValidator ValidationForRegression(String nomeFeature, ValidationStrategy strategy, int kNeighbors, Regression algo_clf)
    {
        //istanzio il gestore dello scarto
        RegressionValidator Validator = new RegressionValidator();

        int totalIterations = strategy.getTotalIterations(this.dataset.size());
        //per ogni caso nel dataset
        for (int i = 0; i < totalIterations; i++)
        {
            //estrarre un caso dal dataset
            //togliere il caso temporaneamente
            HashMap<Integer,Case> TestCaseSet = strategy.getTestSet(this.dataset, i);


            for (Case TestCase : TestCaseSet.values())
            {
                //fare la k-nn con limite 10, usando il caso estratto
                ArrayList<Case> knnResult = this.retrivalKnn(TestCase,kNeighbors);

                //trasformare i casi-Vicini in caseResult
                this.setUsageFeature(nomeFeature, 2);
                ArrayList<CaseResult> ConvertedCase = fromCaseToCaseResult(knnResult);

                //eseguire la Regressione con l'algoritmo specificato
                Double RegressionResult = this.RegressionValue(ConvertedCase, nomeFeature, algo_clf);

                // confrontare il risultato con il suo actuale
                Double RealValue = (Double) TestCase.getFeature(nomeFeature).getValore();

                //se non sono null e non sono nan, allora conta entrambi i valori contali,
                //altrimenti ignora entrambi
                if( ( (RegressionResult != null) && (RealValue != null) )
                        && ( (!RegressionResult.isNaN() ) && (!RealValue.isNaN() ) ) )
                {
                    Validator.addPrevision(RealValue,RegressionResult);
                }

            }

            //ri-inserire i casi rimossi
            ArrayList<Integer> TestCaseSetIndex = new ArrayList<>(TestCaseSet.keySet());
            Collections.sort(TestCaseSetIndex);
            for (int j = 0; j < TestCaseSet.size(); j++)
            {
                this.dataset.add(TestCaseSetIndex.get(j),TestCaseSet.get(j));
            }
        }


        //ottenere una classe risultato
        return Validator;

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
        algo_clf.load(caseResults,nomeFeature);
        return algo_clf.calcolate();
    }

    public MulticlassConfusionMatrix ValidationForClassification(String nomeFeature, ValidationStrategy strategy, int kNeighbors, Classification algo_clf)
    {
        //istanzio la matrice temporanea
        MulticlassConfusionMatrix MatrixTemp = new MulticlassConfusionMatrix(this.metaData.get(nomeFeature));

        int totalIterations = strategy.getTotalIterations(this.dataset.size());
        //per ogni caso nel dataset
        for (int i = 0; i < totalIterations; i++)
        {
            //estrarre un caso dal dataset
            //togliere il caso temporaneamente
            HashMap<Integer,Case> TestCaseSet = strategy.getTestSet(this.dataset, i);

            for (Case TestCase : TestCaseSet.values())
            {
                //fare la k-nn con limite 10, usando il caso estratto
                ArrayList<Case> knnResult = this.retrivalKnn(TestCase,kNeighbors);

                //trasformare i casi-Vicini in caseResult
                this.setUsageFeature(nomeFeature, 2);
                ArrayList<CaseResult> ConvertedCase = fromCaseToCaseResult(knnResult);

                //eseguire la classificazione con l'algoritmo specificato
                String ClassificationResult = this.ClassificationValue(ConvertedCase, nomeFeature, algo_clf);

                MatrixTemp.addValue(TestCase.getFeature(nomeFeature).getValoreToString(),ClassificationResult);

            }

            //ri-inserire i casi rimossi
            ArrayList<Integer> TestCaseSetIndex = new ArrayList<>(TestCaseSet.keySet());
            Collections.sort(TestCaseSetIndex);
            for (int j = 0; j < TestCaseSet.size(); j++)
            {
                this.dataset.add(TestCaseSetIndex.get(j),TestCaseSet.get(j));
            }
        }

        //ottenere una classe risultato
        MatrixTemp.endInsertValue();

        return MatrixTemp;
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
