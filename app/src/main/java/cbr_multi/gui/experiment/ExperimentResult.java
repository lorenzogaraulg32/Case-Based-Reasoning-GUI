package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.plugincomponentssystem.annotation.SupportedOperation;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import javafx.geometry.Orientation;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.*;

public class ExperimentResult extends ControllerGUI {

    //campi grafici
    public ChoiceBox<String> inference_box;
    public VBox main_container;
    public VBox case_numbers_container;
    public VBox case_container;

    //risultati da visualizzare
    ArrayList<InferenceModel> inferences;
    ArrayList<CaseResult> retrived;

    //ciò che è attivo al momento
    InferenceModel activeInference;
    ViewMode viewMode;
    //nome feature  - colore
    Map<String, String> omoColorMap = new HashMap<>();
    Map<String, Double> omoValueMap = new HashMap<>();

    //enum per la view mode
    private enum ViewMode {
        RAW_VALUES,
        OMOGENEITY,
    }


    public void setFields(ArrayList<InferenceModel> inferences, ArrayList<CaseResult> retrived) {
        main_container.setDisable(false);
        this.inferences = inferences;
        this.retrived = retrived;
        viewMode = ViewMode.RAW_VALUES;
        choicheBoxPopulate();


        System.out.println(activeInference.getResults().getStringResultInfo());
        System.out.println(activeInference.getResults().getNumericResultInfo());

        /*Usa activeInference.getResults() per mostrare:
        risultato target
        eventuali info finali
        */

    }

    private void choicheBoxPopulate() {
        inference_box.getItems().clear();
        activeInference = null;
        //la visita dei risultati permette di vedere i risultati per ogni inferenza,
        //quindi riempio un choice_box con quelle selezionate dall'utente quando esegue l'esperimento
        for (InferenceModel i : inferences) {
            if (i.isConsidered()) {
                inference_box.getItems().add(i.getStrategyName());
            }
        }
        if (!inference_box.getItems().isEmpty()) {
            inference_box.getSelectionModel().select(0);
        }
    }

    private void choicheBoxInit() {
        //in base alla strategia scelta carico la tabella
        inference_box.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(oldVal)) {
                activeInference = null;
                for (InferenceModel i : inferences) {
                    if (i.isConsidered()) {
                        if (i.getStrategyName().equals(newVal)) {
                            activeInference = i;
                            break;
                        }
                    }
                }
                if (activeInference != null) {
                    loadCaseTable();
                }

            }
        });

    }

    /**
     * Crea e colora la tabella dei casi recuperati
     */
    private void loadCaseTable() {
        //clear delle mappe e dei container
        omoColorMap.clear();
        omoValueMap.clear();
        case_numbers_container.getChildren().clear();
        case_container.getChildren().clear();

        InferenceResult<?> risultato = activeInference.getResults();
        PackData packData = getMainManager().getConfigManager().getPackData();


        ArrayList<String> nomiFeature = packData.getNomiFeature();

        //creare header tabella, sono tutte label con lo stile specificato
        case_container.getChildren().add(createHeader());
        //aggiungo l'angolo
        createCorner();

        int i = 1;
        for (CaseResult retrivedCase : retrived) {
            //aggiungo header verticale (numero caso)
            Label number = new Label("CASO #" + i);
            number.getStyleClass().addAll("value", "header");
            case_numbers_container.getChildren().add(number);
            Separator sep = new Separator(Orientation.HORIZONTAL);
            sep.getStyleClass().addAll("horizontal_white");
            case_numbers_container.getChildren().add(sep);

            HBox card = new HBox();

            //mostro valori delle features dei casi recuperati e coloro la cella in base all'omogeneità
            for (String nome : nomiFeature) {
                Label value = new Label(retrivedCase.getFeature(nome).getValoreToString());
                value.getStyleClass().addAll("value");
                card.getChildren().add(value);
                parseColor(value, nome);
                sep = new Separator(Orientation.VERTICAL);
                sep.getStyleClass().addAll("vertical_gray_separator");
                card.getChildren().add(sep);
            }
            case_container.getChildren().add(card);
            sep = new Separator(Orientation.HORIZONTAL);
            sep.getStyleClass().addAll("horizontal_black");
            case_container.getChildren().add(sep);
            i++;

        }
        //info: popolazione analizzata
        int numberOfCaseAnalized = risultato.getAnalyzedPopulationInc();
        Object resultValue = risultato.getResult();
    }

    private void parseColor(Label label, String nomeFeature) {
        String omogeneityValue = omoColorMap.get(nomeFeature);
        switch (omogeneityValue) {
            case "High":
                label.getStyleClass().addAll("value", "high");
                break;
            case "Medium":
                label.getStyleClass().addAll("value", "medium");
                break;
            case "Low":
                label.getStyleClass().addAll("value", "low");
                break;
        }

    }

    private HBox createHeader() {

        System.out.println(retrived.size());

        HBox header = new HBox();
        header.getStyleClass().addAll("header");
        ArrayList<String> nomiFeature = getMainManager().getConfigManager().getPackData().getNomiFeature();
        for (String nome : nomiFeature) {
            //devo escludere le feature che hanno ruolo 0.
            getOmoForFeature(getMainManager().getConfigManager().getPackData(), retrived, nome);
            Label nLabel = new Label(nome);
            nLabel.getStyleClass().addAll("value", "header");
            header.getChildren().add(nLabel);
            Separator sep = new Separator(Orientation.VERTICAL);
            sep.getStyleClass().addAll("vertical_white");
            header.getChildren().add(sep);
        }
        return header;
    }

    private void createCorner() {
        Label corner = new Label("CASI / FEATURE");
        corner.getStyleClass().addAll("value", "header");
        case_numbers_container.getChildren().add(corner);
        Separator sep = new Separator(Orientation.HORIZONTAL);
        sep.getStyleClass().addAll("horizontal_white");
        case_numbers_container.getChildren().add(sep);
    }


//classificazione, livello di omogeneità è in StringResultinfo<>

//display risultati inferenza

        /*
        tabella della targetFeature (risultato della previsione)
        for(InferenceResult risultato : results)...{

            // Chiamo entrambi i metodi che recuperano le mappe ciclo for e stampo
            // Hashtable<String, String> stringResultInfo;
            // Hashtable<String, Double> numericResultInfo;
        }

        //operatore di vista e omogeneità sono da fare scegliere ( recuperati da classi classificazione o regressione )

        //stampo tutti i casi recuperati dal retrival ( ArrayList<CaseResult> converted )
        //in una tabella
        //in questa tabella per ogni caso recuperato, per ogni sua feature, visualizzo
        la distanza rispetto al caso in input
        operatore di vista calcola omogeneità e colora la tabella

                //creo un altra tabella che ha il caso prototipale
                //operatore di sintesi popola questa tabella
                + valore numerico valori di vista

        getResult() restituisce il valore della targetFeature del caso prototipale
             */


    /**
     * Calcola il livello di omogeneità per ogni feature, sia numerico che testuale, con lo scopo di colorare le colonne della tabella
     *
     * @param packData    il datapack
     * @param retrieved   il risultato della retrival
     * @param nomeFeature la feature sulla quale calcolare l'omogeneità
     */
    public void getOmoForFeature(PackData packData, ArrayList<CaseResult> retrieved, String nomeFeature) {

        if (retrieved == null || retrieved.isEmpty()) {
            System.out.println("Nessun caso recuperato.");
            return;
        }

        //creo le strategie di inferenza omogeneità per il calcolo
        Classification omogeneityClf = new cbrlib.plugin_components.inference.classificazione.Omogeneity();
        omogeneityClf.setParameter(new HashMap<>());
        Regression omogeneityReg = new cbrlib.plugin_components.inference.regression.Omogeneity();
        omogeneityReg.setParameter(new HashMap<>());

        //recupero il metadato
        Metadata metadata = packData.getMetadataByNome(nomeFeature);
        //recupero l'operazione supportata
        SupportedOperation supportedOp = metadata.getClass().getAnnotation(SupportedOperation.class);
        if (supportedOp == null) {
            System.out.println(nomeFeature + " -> SupportedOperation assente, skip");
        }
        var supportedTypes = Arrays.asList(supportedOp.SupportedType());

        try {
            // FEATURE CATEGORICA
            if (supportedTypes.contains(OperationType.InferenceClassification)) {
                InferenceResult<String> result = packData.applyClasOperator(false, retrieved, nomeFeature, omogeneityClf);

                if (result == null) System.out.println(nomeFeature + " -> risultato nullo");


                String level = result.getResult(); // per classificazione il livello è nel result
                Double numeric = null;

                Hashtable<String, Double> numericInfo = result.getNumericResultInfo();
                if (numericInfo != null) {
                    numeric = numericInfo.get("Omogenity_number");
                }
                omoColorMap.put(nomeFeature, level);
                omoValueMap.put(nomeFeature, numeric);
                //stampa debug
                System.out.println(nomeFeature + " [CATEGORICA] -> livello: " + level + ", valore: " + numeric);
            }
            // FEATURE NUMERICA
            else if (supportedTypes.contains(OperationType.InferenceRegression)) {
                InferenceResult<Double> result = packData.applyRegOperator(false, retrieved, nomeFeature, omogeneityReg);

                if (result == null) System.out.println(nomeFeature + " -> risultato nullo");


                Double numeric = result.getResult(); // per regressione il valore numerico è nel result
                String level = null;

                Hashtable<String, String> stringInfo = result.getStringResultInfo();
                if (stringInfo != null) {
                    level = stringInfo.get("Omogenity_Level");
                }

                omoColorMap.put(nomeFeature, level);
                omoValueMap.put(nomeFeature, numeric);
                //stampa debug
                System.out.println(nomeFeature + " [NUMERICA] -> livello: " + level + ", valore: " + numeric);
            } else {
                System.out.println(nomeFeature + " -> feature non supportata né per classification né per regression");
            }

        } catch (Exception e) {
            System.out.println(nomeFeature + " -> errore nel calcolo omogeneità: " + e.getMessage());
        }
    }


    @Override
    public void init() {
        choicheBoxInit();
    }

    @Override
    public void refresh() {
        //pluto
    }

}
