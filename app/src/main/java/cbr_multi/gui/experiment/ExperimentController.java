package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;

import static cbrlib.packagedata.strategy.retrival.RetrivalStrategy.newRetrivalStrategy;


//TODO: AGGIUNGERE DELLE ICONE CON TOOLTIP PER I VARI CAMPI, IN MANIERA DA NOTIFICARE AD UN UTENETE MENO ESPERTO COSA VOGLIO DIRE TERMINOLOGIE TECNICHE
//TODO: REVISIONE GRAFICA EVENTUALI MIGLIORAMENTI
//TODO: AGGIUNGERE SEZIONE PER MOSTARE LA CORRELAZIONE NON APPENA CAPISCO COSA DEVO FARE VEDERE

public class ExperimentController extends ControllerGUI {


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
    public VBox inference_section;
    public ChoiceBox<String> inference_choice_box;
    public RadioButton radio_classificazione;
    public RadioButton radio_regressione;
    public Label warn_label_inference_strategy;
    public VBox inference_param_container;
    public Button inference_conf_btn;
    public Button experiment_btn;


    @Override
    public void init() {
        scrollBehaviour();
        retrivalStrategySectionInit();
        inferenceSectionInit();
        refresh();
    }

    //controlla se packdata è null o meno
    @Override
    public void refresh() {
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            warn_label.setStyle("-fx-font-size: 20px;");
            new_case_section.setDisable(true);
            retrival_section.setDisable(true);
            inference_section.setDisable(true);
            experiment_btn.setDisable(true);
        } else {
            warn_label.setVisible(false);
            new_case_section.setDisable(false);
            retrival_section.setDisable(false);
            inference_section.setDisable(false);
            experiment_btn.setDisable(false);
        }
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
                    addSeparatorToNewCaseTable();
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
            if (value == null) {
                warn_label.setText("Il valore della feature: " + cardController.getFeature_name() + " è nullo");
                return null;
            }

            newCaseValues.put(
                    cardController.getFeature_name(),
                    value.toString()
            );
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

    /**
     * init del choichebox con i valori all'interno + listener per aggiornare la retrival strategy
     */
    private void retrivalStrategySectionInit() {
        retrival_strategy_choice_box.getItems().clear();
        retrival_strategy_choice_box.getItems().addAll(RetrivalStrategy.getAllSupportedTypes());
        retrival_strategy_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    //imposto la nuova strategia
                    try {
                        getMainManager().getExperimentManager().setRetrivalStrategy(newRetrivalStrategy(newValue));
                        showSettings(retrival_param_container,
                                warn_label_retrival_strategy,
                                retrival_conf_btn,
                                getMainManager().getExperimentManager().getRetrivalParametersSaved(),
                                getMainManager().getExperimentManager().getRetrivalParameterFields(),
                                getMainManager().getExperimentManager().getRetrivalStrategy());
                    } catch (Exception e) {
                        System.out.println("La strategia di retrival è nulla!");
                        e.printStackTrace();
                    }


                }
            }
        });
        retrival_strategy_choice_box.getSelectionModel().select(0);
    }

    /**
     * Salva i parametri impostati dall'utente se validi, warning text altrimenti
     */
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
    private void inferenceSectionInit() {

        //di default selezioniamo la classificazione
        onClassificazioneSelected();

        inference_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    try {
                        if (radio_classificazione.isSelected()) {
                            getMainManager().getExperimentManager().setInferenceStrategy(Classification.newClassificationStrategy(newValue));
                        } else if (radio_regressione.isSelected()) {
                            getMainManager().getExperimentManager().setInferenceStrategy(Regression.newRegressionStrategy(newValue));
                        }
                        showSettings(inference_param_container,
                                warn_label_inference_strategy,
                                inference_conf_btn,
                                getMainManager().getExperimentManager().getInferenceParametersSaved(),
                                getMainManager().getExperimentManager().getInferenceParameterFields(),
                                getMainManager().getExperimentManager().getInferenceStrategy()
                        );

                    } catch (Exception e) {
                        System.out.println("La strategia di inferenza è nulla!");
                        e.printStackTrace();
                    }
                }
            }
        });
        inference_choice_box.getSelectionModel().select(0);
    }


    @FXML
    public void onClassificazioneSelected() {
        radio_classificazione.setSelected(true);
        radio_regressione.setSelected(false);
        inference_choice_box.getItems().clear();
        inference_choice_box.getItems().addAll(Classification.getAllSupportedTypes());
    }

    @FXML
    public void onRegressioneSelected() {
        radio_classificazione.setSelected(false);
        radio_regressione.setSelected(true);
        inference_choice_box.getItems().clear();
        inference_choice_box.getItems().addAll(Regression.getAllSupportedTypes());
    }


    public void onSaveInference() {
        onSaveStrategy(getMainManager().getExperimentManager().getInferenceStrategy(),
                getMainManager().getExperimentManager().getInferenceParameterFields(),
                getMainManager().getExperimentManager().getInferenceParametersSaved(),
                warn_label_inference_strategy,
                inference_conf_btn);
    }






    /*---------------------------------/
        GESTIONE EVENTO ESPERIMENTO
    /---------------------------------*/

    public void onExperimentClick() {
        warn_label.setVisible(true);
        HashMap<String, String> caso = getNewCaseFromTable();
        if (caso == null) {
            warn_label.setText("Il nuovo caso e' incompleto!");
            return;
        }
        String[] orderedValues = buildOrderedCaseValues(caso);
        String result = getMainManager().getExperimentManager().checkExperiment(orderedValues, getMainManager().getConfigManager().getPackData());
        System.out.println("Result: " + result);
        //se il result è null la validazione è andata abuon fine, altrimenti mostro il msg di errore
        if (result == null && getMainManager().getExperimentManager().canRunExperiment()) {
            warn_label.setText("Validazione dati esperimento superata");
            getMainManager().getExperimentManager().runExperiment(orderedValues, getMainManager().getConfigManager().getPackData());
        } else {

            warn_label.setText(result);
        }
    }







    /*---------------------------------/
                  GRAFICA
    /---------------------------------*/

    //blocca lo scrolling verticale e abilita quello orizzontale
    private void scrollBehaviour() {
        new_case_scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            double delta = event.getDeltaY();
            if (delta == 0) return;

            double current = new_case_scroll.getHvalue();
            double range = new_case_scroll.getHmax() - new_case_scroll.getHmin();

            if (range <= 0) return;

            double step = 0.05;
            double newValue = current - Math.signum(delta) * step;

            newValue = Math.max(new_case_scroll.getHmin(), Math.min(new_case_scroll.getHmax(), newValue));
            new_case_scroll.setHvalue(newValue);

            event.consume();
        });
    }

    private void addSeparatorToNewCaseTable() {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("black");
        separator.setMaxHeight(Double.MAX_VALUE);
        new_case_table.getChildren().add(separator);
    }

}
