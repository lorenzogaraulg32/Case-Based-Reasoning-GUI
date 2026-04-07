package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.utility.Collapser;
import cbr_multi.gui.utility.SettingsModel;
import cbrlib.caso.CaseResult;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.plugincomponentssystem.annotation.SupportedOperation;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class ExperimentResult extends ControllerGUI {


    //risultati da visualizzare
    private ArrayList<InferenceModel> inferences;
    private ArrayList<CaseResult> retrived;

    //ciò che è attivo al momento
    private InferenceModel activeInference;
    private Regression activeViewNumeric;
    private Classification activeViewCategoriche;

    //grafica generale
    public ChoiceBox<String> inference_box;
    public ScrollPane main_container;
    public Label warn_label;
    public Button show_res_btn;
    public VBox res_container;

    //----------- operatori di vista -----------//
    public VBox view_operators_container;
    private boolean isViewOperatorCollapsed = false;
    private double viewOperatorsHeight;


    //categorico
    public ChoiceBox<String> op_vista_box_categoriche;
    public Label warn_label_cat;
    public Button cat_strat_btn;
    public VBox cat_param_container;
    public HashMap<String, TextField> catParameterFields = new HashMap<>();
    private final AtomicBoolean catParametersSaved = new AtomicBoolean(false);
    SettingsModel categoricSettingsModel;
    public VBox cat_container_vista;
    Collapser catContainerCollapser;
    public Button cvc_btn;


    //numerico
    public ChoiceBox<String> op_vista_box_numeriche;
    public Label warn_label_num;
    public Button numeric_strat_btn;
    public VBox num_param_container;
    public HashMap<String, TextField> numericParameterFields = new HashMap<>();
    private final AtomicBoolean numericParametersSaved = new AtomicBoolean(false);
    SettingsModel numericSettingsModel;
    Collapser numContainerCollapser;
    public VBox num_container_vista;
    public Button nvc_btn;


    //----------- Casi recuperati -----------//
    public VBox retrived_container;
    public VBox retrived_vertical_header;
    public VBox retrived_value_container;

    //nome feature - colore/valore
    Map<String, String> viewColorMap = new HashMap<>();
    Map<String, Double> viewValueMap = new HashMap<>();

    //----------- Prototipo -----------//
    public VBox prototype_container;
    public VBox prototype_vertical_header;
    public VBox prototype_value_container;
    //nume feature - valore prototipale
    private final Map<String, String> prototype = new HashMap<>();


    @Override
    public void init() {
        initCollapseBehaviour();
        choicheBoxInit();

        //disattivo tutto quello che rappresenta la visione
        res_container.setVisible(false);

        warn_label.setText("");
    }


    @Override
    public void refresh() {

    }

    // Questo metodo viene chiamato solo quando si arriva alla schermata tramite un nuovo esperimento
    //quindi qui dentro nascondo i risultati degli esperimenti successivi, per evitare incongruenze e confusione
    //i risultati saranno visibili poi ad una nuova pressione di showResults()
    public void setFields(ArrayList<InferenceModel> inferences, ArrayList<CaseResult> retrived) {
        this.inferences = inferences;
        this.retrived = retrived;
        choicheBoxPopulate();



        /*
        Usa activeInference.getResults() per mostrare:
        risultato target
        eventuali info finali
        */

    }

    /**
     * Visualizza i risultati dell'esperimento se passano i check, a seguito della pressione del bottone
     */
    public void showResults() {
        //altri check in caso da mettere qua!
        warn_label.setVisible(true);
        retrived_container.setVisible(false);
        setBadLabel(warn_label);
        //controllo vista categorica
        if (!catParametersSaved.get()) {
            warn_label.setText("Parametri visualizzazione categorica non salvati");
            return;
        }
        //controllo vista numerica
        if (!numericParametersSaved.get()) {
            warn_label.setText("Parametri visualizzazione numerica non salvati");
            return;
        }
        //controllo inferenza
        if (activeInference == null) {
            warn_label.setText("Inferenza non selezionata");
            return;
        }

        if (retrived == null || retrived.isEmpty()) {
            setBadLabel(warn_label);
            warn_label.setText("Nessun caso recuperato.");
            return;
        }

        setGoodLabel(warn_label);
        warn_label.setText("Risultati calcolati!");
        res_container.setVisible(false);
        loadCaseTable();

        //todo:
        // caricare il prototipo
        // loadPrototype()
        // caricare il risultato
        // loadResTable()
        // altri risultati da caricare qua!

    }



    /*------------------------------------/
              SEZIONE INFERENZE E
              OPERATORI DI VISTA
    /------------------------------------*/

    private void choicheBoxPopulate() {
        //Inferenza
        inference_box.getItems().clear();
        activeInference = null;
        for (InferenceModel i : inferences) {
            if (i.isConsidered()) {
                inference_box.getItems().add(i.getStrategyName());
            }
        }
        if (!inference_box.getItems().isEmpty()) {
            inference_box.getSelectionModel().select(0);
        }

        //operatori di vista
        op_vista_box_categoriche.getItems().clear();
        activeViewCategoriche = null;
        op_vista_box_categoriche.getItems().addAll(Classification.getAllSupportedTypes(false));
        op_vista_box_categoriche.getSelectionModel().select(0);

        op_vista_box_numeriche.getItems().clear();
        activeViewNumeric = null;
        op_vista_box_numeriche.getItems().addAll(Regression.getAllSupportedTypes(false));
        op_vista_box_numeriche.getSelectionModel().select(0);

    }

    private void choicheBoxInit() {
        //inference box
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
            }
        });

        //operatori di vista
        op_vista_box_categoriche.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(oldVal)) {
                try {
                    activeViewCategoriche = Classification.newClassificationStrategy(op_vista_box_categoriche.getSelectionModel().getSelectedItem());
                    categoricSettingsModel = new SettingsModel(cat_param_container, cat_strat_btn, warn_label_cat);
                    categoricSettingsModel.showSettings(
                            catParametersSaved,
                            catParameterFields,
                            activeViewCategoriche
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        op_vista_box_numeriche.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(oldVal)) {
                try {
                    activeViewNumeric = Regression.newRegressionStrategy(op_vista_box_numeriche.getSelectionModel().getSelectedItem());
                    numericSettingsModel = new SettingsModel(num_param_container, numeric_strat_btn, warn_label_num);
                    numericSettingsModel.showSettings(
                            numericParametersSaved,
                            numericParameterFields,
                            activeViewNumeric
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void onSaveNum(MouseEvent mouseEvent) {
        numericSettingsModel.onSaveStrategy(activeViewNumeric,
                numericParameterFields,
                numericParametersSaved
        );
    }

    public void onSaveCat(MouseEvent mouseEvent) {
        categoricSettingsModel.onSaveStrategy(activeViewCategoriche,
                catParameterFields,
                catParametersSaved
        );
    }


    /*------------------------------------/
               TABELLA RETRIVAL
    /------------------------------------*/
    private void loadCaseTable() {
        //clear delle mappe e dei container
        viewColorMap.clear();
        viewValueMap.clear();
        retrived_vertical_header.getChildren().clear();
        retrived_value_container.getChildren().clear();


        PackData packData = getMainManager().getConfigManager().getPackData();

        ArrayList<String> nomiFeature = packData.getNomiFeature();

        //creare header tabella, sono tutte label con lo stile specificato
        retrived_value_container.getChildren().add(createHeader());
        //se le strategie di vista falliscono quà lo so già!

        //aggiungo l'angolo
        createCorner();

        int i = 1;
        for (CaseResult retrivedCase : retrived) {
            //aggiungo header verticale (numero caso)
            Label number = new Label("CASO #" + i);
            number.getStyleClass().addAll("value", "header");
            retrived_vertical_header.getChildren().add(number);
            addHorizontalWhiteSeparator(retrived_vertical_header);
            HBox card = new HBox();

            //mostro valori delle features dei casi recuperati e coloro la cella in base all'omogeneità
            for (String nome : nomiFeature) {
                Label value = new Label(retrivedCase.getFeature(nome).getValoreToString());
                value.getStyleClass().addAll("value");
                card.getChildren().add(value);
                parseColor(value, nome);
                addVerticalBlackSeparator(card);
            }
            retrived_value_container.getChildren().add(card);
            addHorizontalBlackSeparator(retrived_value_container);
            i++;

        }
        //info: popolazione analizzata
        InferenceResult<?> risultato = activeInference.getResults();
        int numberOfCaseAnalized = risultato.getAnalyzedPopulationInc();
        Object resultValue = risultato.getResult();
    }

    /**
     * Calcola il livello di omogeneità per ogni feature, sia numerico che testuale, con lo scopo di colorare le colonne della tabella
     *
     * @param packData    il datapack
     * @param retrieved   il risultato della retrival
     * @param nomeFeature la feature sulla quale calcolare l'omogeneità
     */
    public void getVistaParametesrFeature(PackData packData, ArrayList<CaseResult> retrieved, String nomeFeature) {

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
                InferenceResult<String> result = packData.applyClasOperator(false, retrieved, nomeFeature, activeViewCategoriche);

                if (result == null) System.out.println(nomeFeature + " -> risultato nullo");


                String level = result.getResult(); // per classificazione il livello è nel result
                Double numeric = null;

                Hashtable<String, Double> numericInfo = result.getNumericResultInfo();
                if (numericInfo != null) {
                    numeric = numericInfo.get("Omogenity_number");
                }
                viewColorMap.put(nomeFeature, level);
                viewValueMap.put(nomeFeature, numeric);
                //stampa debug
                System.out.println(nomeFeature + " [CATEGORICA] -> livello: " + level + ", valore: " + numeric);
            }
            // FEATURE NUMERICA
            else if (supportedTypes.contains(OperationType.InferenceRegression)) {
                InferenceResult<Double> result = packData.applyRegOperator(false, retrieved, nomeFeature, activeViewNumeric);

                if (result == null) System.out.println(nomeFeature + " -> risultato nullo");


                Double numeric = result.getResult(); // per regressione il valore numerico è nel result
                String level = null;

                Hashtable<String, String> stringInfo = result.getStringResultInfo();
                if (stringInfo != null) {
                    level = stringInfo.get("Omogenity_Level");
                }

                viewColorMap.put(nomeFeature, level);
                viewValueMap.put(nomeFeature, numeric);
                //stampa debug
                System.out.println(nomeFeature + " [NUMERICA] -> livello: " + level + ", valore: " + numeric);
            } else {
                System.out.println(nomeFeature + " -> feature non supportata né per classification né per regression");
            }


        } catch (Exception e) {
            System.out.println(nomeFeature + " -> errore nel calcolo omogeneità: " + e.getMessage());

            //! Questo è il workaroud per quando l'utente sceglie strategie che non hanno colorazione/valori nelle mappe,
            //! quindi in teoria non sono ancora supportate come operatori di vista
            warn_label.setText("Startegie scelte non supportate dal sistema");
            setBadLabel(warn_label);
        }
    }

    private void parseColor(Label label, String nomeFeature) {
        try {
            String v = viewColorMap.get(nomeFeature);
            switch (v) {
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
        } catch (Exception e) {
            //se finiamo qua vuol dire che nella mappa dei colori non è presente alcun valore per la feature, quindi semplicemente return
            warn_label.setText("Vista non supportata per alcune features");
            warn_label.setVisible(true);
            setBadLabel(warn_label);
        }
    }

    private HBox createHeader() {
        HBox header = new HBox();
        header.getStyleClass().addAll("header");
        ArrayList<String> nomiFeature = getMainManager().getConfigManager().getPackData().getNomiFeature();
        for (String nome : nomiFeature) {
            //devo escludere le feature che hanno ruolo 0.
            getVistaParametesrFeature(getMainManager().getConfigManager().getPackData(), retrived, nome);
            Label nLabel = new Label(nome);
            nLabel.getStyleClass().addAll("value", "header");
            header.getChildren().add(nLabel);
            addVerticalWhiteSeparator(header);
        }
        return header;
    }

    private void createCorner() {
        Label corner = new Label("CASI / FEATURE");
        corner.getStyleClass().addAll("value", "header");
        retrived_vertical_header.getChildren().add(corner);
        addHorizontalWhiteSeparator(retrived_vertical_header);
    }


    /*------------------------------------/
               TABELLA PROTOTIPO
    /------------------------------------*/

    private void loadPrototypeTable() {
        //pulizia
        prototype_value_container.getChildren().clear();
        prototype_vertical_header.getChildren().clear();
        //riga 0 header
        //riga 1 valori prototipali ( no target )
        //riga 2 vista ( metrica descrittiva )
    }

    private void buildPrototype() {
        //pulisco il vecchio prototipo
        prototype.clear();
        PackData packData = getMainManager().getConfigManager().getPackData();
        for (String nomeFeature : packData.getNomiFeature()) {

            //consideriamo solo le feature descrittive
            Integer usage = packData.getAllFeaturesUsage().get(nomeFeature);
            if (usage == null || usage != 1) {
                continue;
            }

            /*


            try {
                InferenceResult<?> result = packData.applyClasOperator()
            }
            */
        }

    }


    /*------------------------------------/
                 COLLAPSERS
    /------------------------------------*/
    public void collapseCatViewOperatorsSection() {
        catContainerCollapser.collapseViewSection(cvc_btn);
    }

    public void collapseNumViewOperatorsSection() {
        numContainerCollapser.collapseViewSection(nvc_btn);
    }

    private void initCollapseBehaviour() {
        //di default sono collapsed
        catContainerCollapser = new Collapser(cat_container_vista);
        numContainerCollapser = new Collapser(num_container_vista);

        catContainerCollapser.collapseViewSection(cvc_btn);
        numContainerCollapser.collapseViewSection(nvc_btn);
    }



    /*---------------------------------/
             GETTER E SETTER
    /---------------------------------*/

    public boolean isViewOperatorCollapsed() {
        return isViewOperatorCollapsed;
    }

    public void setViewOperatorCollapsed(boolean viewOperatorCollapsed) {
        isViewOperatorCollapsed = viewOperatorCollapsed;
    }
}
