package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ExperimentManager;
import cbr_multi.gui.utility.Collapser;
import cbr_multi.gui.utility.ControllerBridge;
import cbr_multi.gui.utility.SettingsModel;
import cbrlib.caso.Case;
import cbrlib.caso.CaseResult;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.Strategy;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;

import static cbrlib.packagedata.strategy.inference.Regression.Regression.newRegressionStrategy;
import static cbrlib.packagedata.strategy.inference.classificazione.Classification.newClassificationStrategy;
import static cbrlib.packagedata.strategy.retrival.RetrivalStrategy.newRetrivalStrategy;


public class ExperimentController extends ControllerGUI implements ControllerBridge {

    public Label warn_label;
    public AnchorPane main_container;
    public Button experiment_btn;

    //gestione nuovo caso
    public VBox new_case_section;
    public HBox new_case_table;
    public ScrollPane new_case_scroll;

    //gestione retrival strategy
    public VBox retrival_section;
    public ChoiceBox<String> retrival_strategy_choice_box;
    public VBox retrival_param_container;
    public Button retrival_conf_btn;
    public Label warn_label_retrival_strategy;
    public Button rc_btn;
    SettingsModel retrivalSettingsModel;
    Collapser retrivalCollapser;

    //gestione inferenza
    private boolean isRegression = false;
    public VBox inference_section;
    public RadioButton radio_classificazione;
    public RadioButton radio_regressione;
    public HBox strategies_container;
    public ScrollPane inference_section_scroll;
    private final ArrayList<String> inferenceTypes = new ArrayList<String>();
    public Button ic_btn;
    Collapser inferenceCollapser;


    ArrayList<Collapser> allCollapser = new ArrayList<>();

    @Override
    public void init() {
        horizontalScrollingEnabler(new_case_scroll);
        horizontalScrollingEnabler(inference_section_scroll);
        initCollapseBehaviour();
        retrivalStrategySectionInit();
        //init inferenza con scelta classificazione
        onClassificazioneSelected();
        warn_label.setText("");
        warn_label.setVisible(true);
    }

    //controlla se packdata è null o meno
    @Override
    public void refresh() {
        disableOrEnableView();
    }


    /*---------------------------------/
          GESTIONE "NUOVO CASO"
    /---------------------------------*/
    public void loadNewCaseTable() {
        //mappa con nume feature - rulo
        new_case_table.getChildren().clear();
        Hashtable<String, Integer> featureRoles = getMainManager().getConfigManager().getPackData().getAllFeaturesUsage();
        ArrayList<String> nomiFeature = getMainManager().getConfigManager().getPackData().getNomiFeature();
        int count = 0;
        for (String feature : nomiFeature) {
            if (featureRoles.get(feature) == 1) {
                try {
                    new_case_table.getChildren().add(createNewCaseCard(feature, count));
                    addVerticalBlackSeparator(new_case_table);
                    count++;
                } catch (Exception e) {
                    System.out.println("Percorso file della card sbagliato, experiment view");
                    e.printStackTrace();
                }
            }
        }
    }

    private VBox createNewCaseCard(String feature, int count) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/experiment/experiment-new-case-card.fxml"));
        VBox card = fxmlLoader.load();
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        ExperimentNewCaseCardController cardController = fxmlLoader.getController();
        if (count % 2 == 0) {
            card.getStyleClass().add("card-even");
        } else {
            card.getStyleClass().add("card-odd");
        }
        cardController.setFields(feature, getMainManager().getConfigManager());
        cardController.setNav(getNav());
        card.getProperties().put("controller", cardController);
        return card;
    }

    /**
     * @return Mappa contenente le feature descrizione impostate dall'utente
     */
    private HashMap<String, String> getNewCaseFromTable() {
        HashMap<String, String> newCaseValues = new HashMap<>();

        for (Node card : new_case_table.getChildren()) {
            Object controllerObj = card.getProperties().get("controller");

            //se non è una card skippo
            if (!(controllerObj instanceof ExperimentNewCaseCardController cardController)) {
                continue;
            }
            Object value = cardController.getFeatureValue();
            if (value == null && !cardController.isOpzionale()) {
                warn_label.setText("Il valore della feature: " + cardController.getFeature_name() + " e' vuoto");
                return null;
            } else if (value == null && cardController.isOpzionale()) {
                newCaseValues.put(cardController.getFeature_name(), null);
            } else {
                newCaseValues.put(cardController.getFeature_name(), value.toString());
            }
        }

        return newCaseValues;
    }

    /**
     * @param newCaseValues valori recuperati dalla gui
     * @return array di stringhe ordinato in base al datapack, per la creazione del nuovo caso
     */
    private String[] buildOrderedCaseValues(HashMap<String, String> newCaseValues) {
        PackData packData = getMainManager().getConfigManager().getPackData();
        ArrayList<String> nomiFeature = packData.getNomiFeature();
        Hashtable<String, Integer> featureRoles = packData.getAllFeaturesUsage();

        String[] orderedValues = new String[nomiFeature.size()];

        for (int i = 0; i < nomiFeature.size(); i++) {
            String featureName = nomiFeature.get(i);
            Integer role = featureRoles.get(featureName);

            if (role != null && role == 1) {
                orderedValues[i] = newCaseValues.get(featureName);
            } else {
                orderedValues[i] = "";
            }
        }

        return orderedValues;
    }







    /*---------------------------------/
        GESTIONE RETRIVAL STRATEGY
    /---------------------------------*/

    private void retrivalStrategySectionInit() {
        retrival_strategy_choice_box.getItems().clear();
        retrival_strategy_choice_box.getItems().addAll(RetrivalStrategy.getAllSupportedTypes());
        retrival_strategy_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    //imposto la nuova strategia
                    try {
                        getMainManager().getExperimentManager().setRetrivalStrategy(newRetrivalStrategy(newValue));
                        getMainManager().getExperimentManager().setRetrivalStrategyName(newValue);
                        retrivalSettingsModel = new SettingsModel(retrival_param_container, retrival_conf_btn, warn_label_retrival_strategy);
                        retrivalSettingsModel.showSettings(getMainManager().getExperimentManager().getRetrivalParametersSaved(),
                                getMainManager().getExperimentManager().getRetrivalParameterFields(),
                                getMainManager().getExperimentManager().getRetrivalStrategy(), true);
                    } catch (Exception e) {
                        System.out.println("La strategia di retrival e' nulla!");
                        e.printStackTrace();
                    }


                }
            }
        });
        retrival_strategy_choice_box.getSelectionModel().select(0);
    }

    public void onSaveRetrival() {
        retrivalSettingsModel.onSaveStrategy(getMainManager().getExperimentManager().getRetrivalStrategy(),
                getMainManager().getExperimentManager().getRetrivalParameterFields(),
                getMainManager().getExperimentManager().getRetrivalParametersSaved());
    }


    public void collapseRetrivalSection(MouseEvent mouseEvent) {
        retrivalCollapser.collapseViewSection(rc_btn);
    }



    /*---------------------------------/
            GESTIONE INFERENZA
    /---------------------------------*/

    @FXML
    public void onClassificazioneSelected() {
        radio_classificazione.setSelected(true);
        radio_regressione.setSelected(false);
        isRegression = false;
        inferenceTypes.clear();
        //filtro per omogeneità, in caso rimuovere per permettere di usarla come strategia di inferenza
        ArrayList<String> supported = new ArrayList<>();
        for (String strat : Classification.getAllSupportedTypes()) {
            if (!strat.toLowerCase().contains("Omogeneita".toLowerCase())) {
                supported.add(strat);
            }
        }
        inferenceTypes.addAll(supported);
        inferenceSectionInit();
    }

    @FXML
    public void onRegressioneSelected() {
        radio_classificazione.setSelected(false);
        radio_regressione.setSelected(true);
        isRegression = true;
        inferenceTypes.clear();
        //filtro per omogeneità, in caso rimuovere per permettere di usarla come strategia di inferenza
        ArrayList<String> supported = new ArrayList<>();
        for (String strat : Regression.getAllSupportedTypes()) {
            if (!strat.toLowerCase().contains("Omogeneita".toLowerCase())) {
                supported.add(strat);
            }
        }
        inferenceTypes.addAll(supported);
        inferenceSectionInit();
    }

    private void inferenceSectionInit() {
        //di default selezioniamo la classificazione
        strategies_container.getChildren().clear();
        getMainManager().getExperimentManager().getPossibleInferences().clear();
        for (String inference : inferenceTypes) {
            strategies_container.getChildren().add(createNewInferenceCard(inference));
        }
    }

    private Node createNewInferenceCard(String inference) {
        Strategy inferenceObj;
        try {
            if (isRegression) {
                inferenceObj = newRegressionStrategy(inference);
            } else {
                inferenceObj = newClassificationStrategy(inference);
            }
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/ui/experiment/inference_card.fxml"));
            HBox card = fxmlLoader.load();
            InferenceCard cardController = fxmlLoader.getController();
            cardController.setNav(getNav());
            cardController.setMainManager(getMainManager());
            cardController.setFields(inference, inferenceObj, getMainManager());
            card.getProperties().put("controller", cardController);
            getMainManager().getExperimentManager().getPossibleInferences().add(cardController.getInferenceSettings());
            return card;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void collapseInferenceSection() {
        inferenceCollapser.collapseViewSection(ic_btn);
    }






    /*---------------------------------/
        GESTIONE EVENTO ESPERIMENTO
    /---------------------------------*/

    public void onExperimentClick() {
        ExperimentManager experimentManager = getMainManager().getExperimentManager();
        PackData packData = getMainManager().getConfigManager().getPackData();

        warn_label.setVisible(true);
        setBadLabel(warn_label);
        /* come si crea il caso realmente
        HashMap<String, String> caso = getNewCaseFromTable();
        if (caso == null) {
            return;
        }
        String[] orderedValues = buildOrderedCaseValues(caso);
        */

        /*caso di test*/
        HashMap<String, String> newCaseMap = new HashMap<>();

        newCaseMap.put("age", "26");
        newCaseMap.put("height", "181");
        newCaseMap.put("weight", "74");
        newCaseMap.put("team", "Bologna");
        newCaseMap.put("experience_years", "5");
        newCaseMap.put("preferred_foot", "right");
        newCaseMap.put("skills", "passing-vision-control");
        newCaseMap.put("injury_history", "none");
        newCaseMap.put("speed", "7.4");
        newCaseMap.put("stamina", "8.2");
        newCaseMap.put("strength", "7.1");
        newCaseMap.put("nationality", "Italy");
        newCaseMap.put("contract_years", "4");
        newCaseMap.put("market_value", "15.0");
        newCaseMap.put("traits", "creative");
        newCaseMap.put("passing_accuracy", "85");
        newCaseMap.put("goals_last_season", "5");
        newCaseMap.put("training_focus", "passing-vision");
        newCaseMap.put("assists_last_season", "8");


        String[] orderedValues = buildOrderedCaseValues(newCaseMap);

        //se il result è null la validazione è andata abuon fine, altrimenti mostro il msg di errore
        if (experimentManager.checkExperiment(orderedValues, packData, warn_label)) {
            setGoodLabel(warn_label);
            warn_label.setText("Esperimento in corso...");

            //caso nuovo usato per l'esperimento
            Case newCase = createCaseForExperiment(packData, orderedValues);

            //risultati della retrival
            ArrayList<CaseResult> retrived = experimentManager.runRetrival(packData, newCase, warn_label);

            if (retrived == null) {
                return;
            }


            if (isRegression) {
                boolean esito = getMainManager().getExperimentManager().runRegressionExperiment(retrived, packData, warn_label);
                if (!esito) {
                    setBadLabel(warn_label);
                    return;
                }
            } else {
                boolean esito = getMainManager().getExperimentManager().runClassificationExperiment(retrived, packData, warn_label);
                if (!esito) {
                    setBadLabel(warn_label);
                    return;
                }
            }

            //redirect alla pagine di visualizzazione
            experimentResultValuesInit(getNav(), getMainManager().getExperimentManager().getPossibleInferences(), retrived);

            //notifica completamento
            warn_label.setText("Esperimento Completato!");
            setGoodLabel(warn_label);
        } else {
            //do nothing viene già stampato l'errore corrispondente
        }
    }


    private Case createCaseForExperiment(PackData packData, String[] casoValues) {

        ArrayList<String> nomiFeature = packData.getNomiFeature();
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();

        Case newCase = new Case();

        for (int i = 0; i < nomiFeature.size(); i++) {
            String featureName = nomiFeature.get(i);
            Integer role = roles.get(featureName);
            // aggiungo solo le feature descrizione
            if (role != null && role == 1) {
                newCase.addFeature(featureName, packData.newFeature(featureName, casoValues[i]));
            }
        }

        System.out.println("===== NUOVO CASO =====");
        newCase.printAllFeature(System.out);
        System.out.println("======================");

        return newCase;
    }

    /*---------------------------------/
                  GRAFICA
    /---------------------------------*/

    private void disableOrEnableView() {
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            warn_label.setVisible(true);
            setBadLabel(warn_label);
            main_container.setDisable(true);
        } else {
            main_container.setDisable(false);

        }
    }


    private void initCollapseBehaviour() {
        //di default sono collapsed
        retrivalCollapser = new Collapser(retrival_section);
        inferenceCollapser = new Collapser(inference_section);

        allCollapser.add(retrivalCollapser);
        allCollapser.add(inferenceCollapser);

        retrivalCollapser.collapseViewSection(rc_btn);
        inferenceCollapser.collapseViewSection(ic_btn);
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

        retrivalCollapser.collapseViewSection(rc_btn);
        inferenceCollapser.collapseViewSection(ic_btn);

    }

}
