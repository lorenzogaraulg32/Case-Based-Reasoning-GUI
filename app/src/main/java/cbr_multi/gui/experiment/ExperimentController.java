package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ControllerBridge;
import cbr_multi.gui.managers.ExperimentManager;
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


//TODO: AGGIUNGERE DELLE ICONE CON TOOLTIP PER I VARI CAMPI, IN MANIERA DA NOTIFICARE AD UN UTENETE MENO ESPERTO COSA VOGLIO DIRE TERMINOLOGIE TECNICHE
//TODO: REVISIONE GRAFICA EVENTUALI MIGLIORAMENTI
//TODO: AGGIUNGERE SEZIONE PER MOSTARE LA CORRELAZIONE NON APPENA CAPISCO COSA DEVO FARE VEDERE

public class ExperimentController extends ControllerGUI implements ControllerBridge {


    public Label warn_label;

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

    //gestione inferenza
    private boolean isRegression = false;
    public VBox inference_section;
    public RadioButton radio_classificazione;
    public RadioButton radio_regressione;
    public HBox strategies_container;
    private final ArrayList<String> inferenceTypes = new ArrayList<String>();

    public Button experiment_btn;


    @Override
    public void init() {
        horizontalScrollingEnabler(new_case_scroll);
        retrivalStrategySectionInit();
        warn_label.setText("");
        warn_label.setVisible(true);
        refresh();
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
                        showSettings(retrival_param_container,
                                warn_label_retrival_strategy,
                                retrival_conf_btn,
                                getMainManager().getExperimentManager().getRetrivalParametersSaved(),
                                getMainManager().getExperimentManager().getRetrivalParameterFields(),
                                getMainManager().getExperimentManager().getRetrivalStrategy());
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
        onSaveStrategy(getMainManager().getExperimentManager().getRetrivalStrategy(),
                getMainManager().getExperimentManager().getRetrivalParameterFields(),
                getMainManager().getExperimentManager().getRetrivalParametersSaved(),
                warn_label_retrival_strategy,
                retrival_conf_btn);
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
        inferenceTypes.addAll(Classification.getAllSupportedTypes());
        inferenceSectionInit();
    }

    @FXML
    public void onRegressioneSelected() {
        radio_classificazione.setSelected(false);
        radio_regressione.setSelected(true);
        isRegression = true;
        inferenceTypes.clear();
        inferenceTypes.addAll(Regression.getAllSupportedTypes());
        inferenceSectionInit();
    }

    private void inferenceSectionInit() {
        //di default selezioniamo la classificazione


        strategies_container.getChildren().clear();
        getMainManager().getExperimentManager().getSelectedInferences().clear();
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
            cardController.setFields(inference, inferenceObj);
            cardController.setNav(getNav());
            card.getProperties().put("controller", cardController);
            getMainManager().getExperimentManager().getSelectedInferences().add(cardController.getInferenceSettings());
            return card;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }








    /*---------------------------------/
        GESTIONE EVENTO ESPERIMENTO
    /---------------------------------*/

    public void onExperimentClick() {
        ExperimentManager experimentManager = getMainManager().getExperimentManager();
        PackData packData = getMainManager().getConfigManager().getPackData();

        warn_label.setVisible(true);
        setBadLabel(warn_label);

        HashMap<String, String> caso = getNewCaseFromTable();
        if (caso == null) {
            return;
        }
        //ordino il caso
        String[] orderedValues = buildOrderedCaseValues(caso);

        //se il result è null la validazione è andata abuon fine, altrimenti mostro il msg di errore
        if (experimentManager.checkExperiment(orderedValues, packData, warn_label)) {
            setGoodLabel(warn_label);
            warn_label.setText("Esperimento in corso...");
            //retrival
            Case newCase = createCaseForExperiment(packData, orderedValues);
            ArrayList<CaseResult> retrived = experimentManager.runRetrival(packData, newCase, warn_label);

            if (isRegression) {
                boolean esito = getMainManager().getExperimentManager().runRegressionExperiment(retrived, packData, warn_label);
                if (!esito) {
                    return;
                }
            } else {
                boolean esito = getMainManager().getExperimentManager().runClassificationExperiment(retrived, packData, warn_label);
                if (!esito) {
                    return;
                }
            }
            experimentResultValuesInit(getNav(), getMainManager().getExperimentManager().getSelectedInferences(), retrived);
            getNav().showExperimentResults();
            warn_label.setText("Esperimento Completato!");
            setGoodLabel(warn_label);
        } else {
            //do nothing viene già stampato l'errore corrispondente
        }
    }

    //display risultati inferenza

        /* s
        // tabella della targetFeature (risultato della previsione)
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
            new_case_section.setDisable(true);
            retrival_section.setDisable(true);
            inference_section.setDisable(true);
            experiment_btn.setDisable(true);
        } else {
            new_case_section.setDisable(false);
            retrival_section.setDisable(false);
            inference_section.setDisable(false);
            experiment_btn.setDisable(false);
        }
    }


}
