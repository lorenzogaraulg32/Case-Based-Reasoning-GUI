package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.utility.Collapser;
import cbr_multi.gui.utility.SettingsModel;
import cbrlib.caso.CaseResult;
import cbrlib.feature.Feature;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.plugincomponentssystem.annotation.SupportedOperation;
import cbrlib.plugincomponentssystem.annotation.specification.OperationType;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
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
    public ScrollPane case_scroll;

    //nome feature - colore/valore
    Map<String, String> viewColorMap = new HashMap<>();
    Map<String, Double> viewValueMap = new HashMap<>();

    //----------- Prototipo -----------//
    public VBox prototype_container;
    public HBox proto_value_container;
    public ScrollPane prototype_scroll;
    private final Map<Collapser, Button> allCardsCollapser = new HashMap<>();

    //----------- Predizione -----------//
    public VBox prediction_res_container;
    public VBox pres_res_vertical_header;
    public VBox prediction_value_container;
    public ScrollPane prediction_scroll;
    public HBox res_hbox;


    private final ArrayList<Collapser> allCollapser = new ArrayList<>();


    @Override
    public void init() {
        horizontalScrollingEnabler(case_scroll);
        horizontalScrollingEnabler(prototype_scroll);
        horizontalScrollingEnabler(prediction_scroll);
        initCollapseBehaviour();
        choicheBoxInit();
        res_container.setVisible(false);
        warn_label.setText("");


    }


    @Override
    public void refresh() {
        //do nothing
    }

    // Questo metodo viene chiamato solo quando si arriva alla schermata tramite un nuovo esperimento
    //quindi qui dentro nascondo i risultati degli esperimenti successivi, per evitare incongruenze e confusione
    //i risultati saranno visibili poi ad una nuova pressione di showResults()
    public void setFields(ArrayList<InferenceModel> inferences, ArrayList<CaseResult> retrived) {
        this.inferences = inferences;
        this.retrived = retrived;
        choicheBoxPopulate();
    }

    /**
     * Visualizza i risultati dell'esperimento se passano i check, a seguito della pressione del bottone
     */
    public void showResults() {
        //altri check in caso da mettere qua!
        warn_label.setVisible(true);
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
        if (activeInference == null || activeInference.getResults() == null) {
            warn_label.setText("Inferenza non selezionata o non eseguita");
            return;
        }

        if (retrived == null || retrived.isEmpty()) {
            setBadLabel(warn_label);
            warn_label.setText("Nessun caso recuperato.");
            return;
        }

        setGoodLabel(warn_label);
        warn_label.setText("Risultati calcolati!");
        res_container.setVisible(true);

        //casi recuperati
        loadCaseTable();

        //prototipo
        loadPrototypeTable();

        //risultato predizione
        loadResTable();


    }



    /*------------------------------------/
              SEZIONE INFERENZE E
              OPERATORI DI VISTA
    /------------------------------------*/

    private void choicheBoxPopulate() {
        //Inferenza
        inference_box.getItems().clear();
        activeInference = null;

        if (inferences == null) {
            warn_label.setText("Nessuna inferenza disponibile");
            setBadLabel(warn_label);
            return;
        }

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
        ArrayList<String> supportedClass = new ArrayList<>();
        for (String strat : Classification.getAllSupportedTypes()) {
            if (strat.toLowerCase().contains("Omogeneita".toLowerCase())) {
                supportedClass.add(strat);
            }
        }
        op_vista_box_categoriche.getItems().addAll(supportedClass);


        op_vista_box_numeriche.getItems().clear();
        activeViewNumeric = null;
        ArrayList<String> supportedReg = new ArrayList<>();
        for (String strat : Regression.getAllSupportedTypes()) {
            if (strat.toLowerCase().contains("Omogeneita".toLowerCase())) {
                supportedReg.add(strat);
            }
        }
        op_vista_box_numeriche.getItems().addAll(supportedReg);

        if (!op_vista_box_categoriche.getItems().isEmpty()) {
            op_vista_box_categoriche.getSelectionModel().select(0);
        }
        if (!op_vista_box_numeriche.getItems().isEmpty()) {
            op_vista_box_numeriche.getSelectionModel().select(0);
        }
    }

    private void choicheBoxInit() {
        //inference box
        inference_box.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.equals(oldVal)) {
                activeInference = null;
                if (inferences == null) {
                    warn_label.setText("Nessuna inferenza disponibile");
                    setBadLabel(warn_label);
                    return;
                }
                for (InferenceModel i : inferences) {
                    if (i.isConsidered()) {
                        if (i.getStrategyName().equalsIgnoreCase(newVal)) {
                            activeInference = i;
                            if (res_container.isVisible()) {
                                loadResTable();
                            }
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
                            activeViewCategoriche,
                            true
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
                            activeViewNumeric,
                            true
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void onSaveNum(MouseEvent mouseEvent) {
        if (numericSettingsModel == null || activeViewNumeric == null) return;
        numericSettingsModel.onSaveStrategy(activeViewNumeric,
                numericParameterFields,
                numericParametersSaved
        );
    }

    public void onSaveCat(MouseEvent mouseEvent) {
        if (categoricSettingsModel == null || activeViewCategoriche == null) return;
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
        Label corner = new Label("CASI / FEATURE");
        corner.getStyleClass().addAll("value", "header");
        retrived_vertical_header.getChildren().add(corner);
        addHorizontalWhiteSeparator(retrived_vertical_header);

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
                if (packData.getAllFeaturesUsage().get(nome) == 0) continue;
                Label l = new Label();
                Feature feature = retrivedCase.getFeature(nome);
                Object value = (feature != null) ? feature.getValore() : null;

                if (value == null) {
                    System.out.println("Valore nullo rilevato per feature: " + nome);
                    l.setText("");
                } else {
                    l.setText(value.toString());
                }

                l.getStyleClass().add("value");
                card.getChildren().add(l);
                parseColor(l, nome);
                addVerticalBlackSeparator(card);
            }
            retrived_value_container.getChildren().add(card);
            addHorizontalBlackSeparator(retrived_value_container);
            i++;

        }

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
        if (metadata == null) {
            warn_label.setText("Metadata non trovato per la feature: " + nomeFeature);
            setBadLabel(warn_label);
            return;
        }
        //recupero l'operazione supportata
        SupportedOperation supportedOp = metadata.getClass().getAnnotation(SupportedOperation.class);
        if (supportedOp == null) {
            warn_label.setText("meatdato senza SupportedOperation");
            setBadLabel(warn_label);
            return;
        }
        var supportedTypes = Arrays.asList(supportedOp.SupportedType());

        try {
            // FEATURE CATEGORICA
            if (supportedTypes.contains(OperationType.InferenceClassification)) {
                InferenceResult<String> result = packData.applyClasOperator(false, retrieved, nomeFeature, activeViewCategoriche);

                if (result == null) {
                    viewColorMap.put(nomeFeature, null);
                    viewValueMap.put(nomeFeature, null);
                    return;
                }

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

                if (result == null) {
                    viewColorMap.put(nomeFeature, null);
                    viewValueMap.put(nomeFeature, null);
                    return;
                }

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
            if (getMainManager().getConfigManager().getPackData().getAllFeaturesUsage().get(nome) == 0) continue;
            getVistaParametesrFeature(getMainManager().getConfigManager().getPackData(), retrived, nome);
            Label nLabel = new Label(nome);
            nLabel.getStyleClass().addAll("value", "header");
            header.getChildren().add(nLabel);
            addVerticalWhiteSeparator(header);
        }
        return header;
    }


    /*------------------------------------/
               TABELLA PROTOTIPO
    /------------------------------------*/

    private void loadPrototypeTable() {
        //pulizia
        proto_value_container.getChildren().clear();
        allCardsCollapser.clear();

        PackData packData = getMainManager().getConfigManager().getPackData();
        int i = 0;
        for (String nomeFeature : packData.getNomiFeature()) {

            //consideriamo solo le feature descrittive
            Integer usage = packData.getAllFeaturesUsage().get(nomeFeature);
            if (usage == null || usage != 1) {
                continue;
            }
            try {
                proto_value_container.getChildren().add(createProtoCard(nomeFeature, i));
                addVerticalBlackSeparator(proto_value_container);
            } catch (Exception e) {
                System.out.println("path protocard sbagliato");
            }
            i++;
        }
    }

    private AnchorPane createProtoCard(String nomeFeature, int i) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/experiment/proto_card.fxml"));
        AnchorPane protoCard = fxmlLoader.load();
        ProtoCard cardController = fxmlLoader.getController();
        Metadata metadata = getMainManager().getConfigManager().getPackData().getMetadataByNome(nomeFeature);
        cardController.setFields(nomeFeature, metadata, this);
        cardController.setNav(getNav());
        if (i % 2 == 0) {
            protoCard.getStyleClass().add("card-even");
        } else {
            protoCard.getStyleClass().add("card-odd");
        }

        allCardsCollapser.put(cardController.collapser, cardController.c_btn);

        return protoCard;
    }


    /*------------------------------------/
              RISULTATI PREDIZIONE
    /------------------------------------*/
    private void loadResTable() {
        prediction_value_container.getChildren().clear();
        pres_res_vertical_header.getChildren().clear();

        if (activeInference == null || activeInference.getResults() == null) {
            warn_label.setText("Nessun risultato disponibile");
            setBadLabel(warn_label);
            warn_label.setVisible(true);
            return;

        }

        //recupero della predizione
        Object res = activeInference.getResults().getResult();
        String result = String.valueOf(res);

        String target = "";

        Hashtable<String, Integer> roles = getMainManager().getConfigManager().getPackData().getAllFeaturesUsage();
        for (Map.Entry<String, Integer> entry : roles.entrySet()) {
            if (entry.getValue() != null && entry.getValue() == 2) {
                target = entry.getKey();
                break;
            }
        }

        //prima colonna


        //angolo (riga 0)
        Label corner = new Label("");
        corner.getStyleClass().addAll("value", "header");
        pres_res_vertical_header.getChildren().add(corner);
        addHorizontalWhiteSeparator(pres_res_vertical_header);

        //nome della strategia di inferenza (riga 1)
        Label stratLabel = new Label(activeInference.getStrategyName());
        stratLabel.getStyleClass().addAll("value", "header");
        pres_res_vertical_header.getChildren().add(stratLabel);
        addHorizontalWhiteSeparator(pres_res_vertical_header);

        //seconda colonna
        //nome della feature target
        HBox header = new HBox();
        header.getStyleClass().addAll("header");
        Label featureNameLabel = new Label(target);
        featureNameLabel.getStyleClass().addAll("value", "header");
        header.getChildren().add(featureNameLabel);
        addVerticalBlackSeparator(header);
        prediction_value_container.getChildren().add(header);


        //valore della predizione
        HBox row = new HBox();
        Label resLabel = new Label(result);
        resLabel.getStyleClass().addAll("value");
        row.getChildren().add(resLabel);
        addVerticalBlackSeparator(row);
        prediction_value_container.getChildren().add(row);
        Separator sep = new Separator(Orientation.HORIZONTAL);
        sep.getStyleClass().addAll("last_sep");
        prediction_value_container.getChildren().add(sep);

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

        allCollapser.add(catContainerCollapser);
        allCollapser.add(numContainerCollapser);

        catContainerCollapser.collapseViewSection(cvc_btn);
        numContainerCollapser.collapseViewSection(nvc_btn);
    }

    public void collapseBehaviourAllProto(MouseEvent mouseEvent) {
        boolean atLeastOneExtended = false;

        for (Collapser collapser : allCardsCollapser.keySet()) {
            if (!collapser.isCollapsed()) {
                atLeastOneExtended = true;
                break;
            }
        }

        for (Map.Entry<Collapser, Button> entry : allCardsCollapser.entrySet()) {
            Collapser collapser = entry.getKey();
            Button btn = entry.getValue();

            collapser.setCollapsed(!atLeastOneExtended);
            collapser.collapseViewSection(btn);
        }
    }

    public void collapseBehaviourAll(MouseEvent mouseEvent) {
        boolean atLeastOneExtended = false;
        for (Collapser collapser : allCollapser) {
            if (!collapser.isCollapsed()) {
                atLeastOneExtended = true;
                break;
            }
        }

        for (Collapser collapser : allCollapser) {
            collapser.setCollapsed(!atLeastOneExtended);
        }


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

    public ArrayList<CaseResult> getRetrived() {
        return retrived;
    }

    public void setRetrived(ArrayList<CaseResult> retrived) {
        this.retrived = retrived;
    }

    public void resetWarn(){
        warn_label.setText("");
    }


}
