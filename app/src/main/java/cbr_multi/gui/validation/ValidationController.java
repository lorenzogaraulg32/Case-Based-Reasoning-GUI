package cbr_multi.gui.validation;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.ConfigManager;
import cbr_multi.gui.managers.ExperimentManager;
import cbrlib.packagedata.PackData;
import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.packagedata.strategy.retrival.RetrivalStrategy;
import cbrlib.packagedata.strategy.validation.ValidationStrategy;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class ValidationController extends ControllerGUI {

    public VBox main_container;
    public Label warn_label;

    String point = "\u2022 ";
    //sezione valori selezionati prima
    public Label label_selected_feature;
    private final String featurePrefix = point + "\"Feature Soluzione\" attuale = ";
    public Label label_selected_retrieval;
    private final String retrivalPrefix = point + "\"Strategia di Recupero\" attuale = ";
    public Label label_selected_inference;
    private final String inferencePrefix = point + "\"Strategia di Inferenza\" attuale = ";

    //sezione scelta del tipo di validazione
    public VBox retrival_section;
    public ChoiceBox<String> validation_strategy_choice_box;
    public Label warn_label_validation_strategy;
    public Button validation_conf_btn;
    public VBox validation_param_container;


    //campi globali utili per la validazione
    ValidationStrategy validationStrategy;
    private final HashMap<String, TextField> validationParamFields = new HashMap<>();
    private final AtomicBoolean validationParametersSaved = new AtomicBoolean(false);


    public VBox button_container;

    @Override
    public void init() {
        validationSectionInit();
        selectedValuesLabelsRefresh();
        refresh();
    }


    @Override
    public void refresh() {
        disableOrEnableView();
        if (getMainManager().getConfigManager().getPackData() == null) return;
        selectedValuesLabelsRefresh();
    }


    public void onValidationClicked(ActionEvent actionEvent) {
        if (checkValidationRequisites()) {
            //esegui validazione

            Object result = runValidation(getMainManager().getConfigManager().getPackData(), validationStrategy);
            if (result == null) {
                //l'inferenza non era ne classificazione ne regressione, caso impossibile
                warn_label.setText("Errore critico");
                warn_label.setTooltip(new Tooltip("Il tipo di inferenza risulta nullo"));
                setBadLabel(warn_label);
                return;
            }
            System.out.println("===== RISULTATO VALIDAZIONE =====");
            System.out.println(result);
            System.out.println("=================================");

            warn_label.setVisible(true);
            setGoodLabel(warn_label);
            warn_label.setText("Validazione eseguita correttamente");

            //mostra risultati
        } else {
            //non fare nulla, l'errore è già essere visibile
        }

    }


    public Object runValidation(PackData packData, ValidationStrategy validationStrategy) {
        String targetFeature = getTargetFeature(packData);
        InferenceBase inferenceStrategy = getMainManager().getExperimentManager().getInferenceStrategy();
        RetrivalStrategy retrivalStrategy = getMainManager().getExperimentManager().getRetrivalStrategy();

        System.out.println("Inference object: " + inferenceStrategy);
        System.out.println("Inference class: " + inferenceStrategy.getClass().getName());
        System.out.println("Inference params: " + inferenceStrategy.getParameter());

        if (inferenceStrategy instanceof Classification) {
            return packData.ValidationForClassification(
                    targetFeature,
                    retrivalStrategy,
                    validationStrategy,
                    (Classification) inferenceStrategy
            );
        }

        if (inferenceStrategy instanceof Regression) {
            return packData.ValidationForRegression(
                    targetFeature,
                    retrivalStrategy,
                    validationStrategy,
                    (Regression) inferenceStrategy
            );
        }

        return null;
    }


    /*------------------------------------/
              SEZIONE VALIDAZIONE
    /------------------------------------*/
    private void validationSectionInit() {
        validation_strategy_choice_box.getItems().clear();
        validation_strategy_choice_box.getItems().addAll(ValidationStrategy.getAllSupportedTypes());
        validation_strategy_choice_box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    try {
                        validationStrategy = ValidationStrategy.newValidationStrategy(newValue);
                        showSettings(validation_param_container,
                                warn_label_validation_strategy,
                                validation_conf_btn,
                                validationParametersSaved,
                                validationParamFields,
                                validationStrategy);
                    } catch (Exception e) {
                        //l'eccezione è solo quando arriva null al metodo che crea la nuova validation strategy
                        System.out.println("La strategia di validazione e' nulla!");
                        e.printStackTrace();
                    }
                }
            }

        });
        validation_strategy_choice_box.getSelectionModel().select(0);
    }

    public void onSaveValidation(MouseEvent mouseEvent) {
        onSaveStrategy(validationStrategy,
                validationParamFields,
                validationParametersSaved,
                warn_label_validation_strategy,
                validation_conf_btn);
    }

    private boolean checkValidationRequisites() {
        ExperimentManager experimentManager = getMainManager().getExperimentManager();
        warn_label.setVisible(true);
        setBadLabel(warn_label);
        String warning = "";


        //check 1 feature target
        warning = experimentManager.checkTarget(getMainManager().getConfigManager().getPackData());
        if (!experimentManager.isCheckTarget()) {
            warn_label.setText(warning);
            return false;
        }

        //check 2 retrival Strategy e parametri
        warning = experimentManager.checkretrival();
        if (!experimentManager.isCheckRetrival()) {
            warn_label.setText(warning);
            return false;
        }

        //check 3 inference Stategy e parametri
        warning = experimentManager.checkInference(getMainManager().getConfigManager().getPackData());
        if (!experimentManager.isCheckInference()) {
            warn_label.setText(warning);
            return false;
        }


        //check 4 validation Strategy e parametri
        if (validationStrategy == null || !validationParametersSaved.get()) {
            warn_label.setText("Errore nella strategia di validazione");
            return false;
        }

        //tutti i check passati
        setGoodLabel(warn_label);
        warn_label.setText("La validazione puo' essere eseguita");
        return true;
    }



    /*------------------------------------/
                   GRAFICA
    /------------------------------------*/

    private void selectedValuesLabelsRefresh() {
        ExperimentManager experimentManager = getMainManager().getExperimentManager();
        ConfigManager configManager = getMainManager().getConfigManager();

        if (!experimentManager.isSolutionSelected() || configManager.getPackData() == null) {
            label_selected_feature.setText(featurePrefix + "nessuna");
            setBadLabel(label_selected_feature);
        } else {
            label_selected_feature.setText(featurePrefix + getTargetFeature(configManager.getPackData()));
            setGoodLabel(label_selected_feature);
        }

        if (experimentManager.getRetrivalStrategy() == null) {
            label_selected_retrieval.setText(retrivalPrefix + "nessuna");
            setBadLabel(label_selected_retrieval);
        } else {
            label_selected_retrieval.setText(retrivalPrefix + experimentManager.getRetrivalStrategyName());
            setGoodLabel(label_selected_retrieval);
        }

        if (experimentManager.getInferenceStrategy() == null) {
            label_selected_inference.setText(inferencePrefix + "nessuna");
            setBadLabel(label_selected_inference);
        } else {
            label_selected_inference.setText(inferencePrefix + experimentManager.getInferenceStrategyName());
            setGoodLabel(label_selected_inference);
        }


    }

    private void disableOrEnableView() {
        if (getMainManager().getConfigManager().getPackData() == null) {
            warn_label.setText("Non e' stato generato alcun datapack");
            warn_label.setVisible(true);
            main_container.setDisable(true);
            button_container.setDisable(true);
        } else {
            warn_label.setVisible(false);
            main_container.setDisable(false);
            button_container.setDisable(false);
        }
    }





    /*------------------------------------/
                   UTILITY
    /------------------------------------*/

    private String getTargetFeature(PackData packData) {
        Hashtable<String, Integer> roles = packData.getAllFeaturesUsage();

        for (Map.Entry<String, Integer> entry : roles.entrySet()) {
            if (entry.getValue() != null && entry.getValue() == 2) {
                return entry.getKey();
            }
        }
        return null;
    }


}
