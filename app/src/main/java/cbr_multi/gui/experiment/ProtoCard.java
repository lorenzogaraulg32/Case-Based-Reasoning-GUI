package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.utility.Collapser;
import cbr_multi.gui.utility.SettingsModel;
import cbrlib.metadata.Metadata;
import cbrlib.metadata.default_type.MetadataString;
import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.inference.Regression.Regression;
import cbrlib.packagedata.strategy.inference.classificazione.Classification;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataComposit;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataDouble;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import static cbrlib.packagedata.strategy.inference.Regression.Regression.newRegressionStrategy;
import static cbrlib.packagedata.strategy.inference.classificazione.Classification.newClassificationStrategy;

public class ProtoCard extends ControllerGUI {

    public Label nome_feature;
    public Button c_btn;
    public VBox inference_container;
    public ChoiceBox<String> box;
    public Label warn_label;
    public Button save_btn;
    public VBox param_container;
    public Label proto_value;
    Metadata featureMetadata;
    InferenceBase selectedInference;
    Collapser collapser;
    SettingsModel settingsModel;
    private boolean isRegression = false;
    private final HashMap<String, TextField> paramFields = new HashMap<>();
    private final AtomicBoolean paramSaved = new AtomicBoolean(false);
    ExperimentResult resController;

    @Override
    public void init() {

    }

    @Override
    public void refresh() {

    }

    public void setFields(String nome, Metadata metadata, ExperimentResult resController) {
        initCollapseBehaviour();
        this.resController = resController;
        nome_feature.setText(nome);
        this.featureMetadata = metadata;
        if (featureMetadata instanceof MetadataString || featureMetadata instanceof MetadataComposit) {
            isRegression = false;
        } else if (featureMetadata instanceof MetadataDouble) {
            isRegression = true;
        }
        boxInit();

    }

    private void boxInit() {
        box.getItems().clear();
        if (isRegression) {
            for (String strat : Regression.getAllSupportedTypes()) {
                box.getItems().add(strat);
            }
        } else {
            for (String strat : Classification.getAllSupportedTypes()) {
                box.getItems().add(strat);
            }
        }

        box.getItems().addFirst("Nessuna");


        box.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                if (!newValue.equals(oldValue)) {
                    param_container.getChildren().clear();
                    paramFields.clear();
                    paramSaved.set(false);
                    proto_value.setText("");
                    //nessuna -> reset
                    if (newValue.equalsIgnoreCase("Nessuna")) {
                        selectedInference = null;
                        paramSaved.set(true);
                        save_btn.setDisable(true);
                        warn_label.setVisible(false);
                        proto_value.setText("none");
                        return;
                    } else {
                        save_btn.setDisable(false);
                        warn_label.setVisible(true);
                    }

                    //creo l'inferenza
                    if (isRegression) {
                        try {
                            selectedInference = newRegressionStrategy(newValue);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        try {
                            selectedInference = newClassificationStrategy(newValue);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    //show settings
                    settingsModel = new SettingsModel(param_container, save_btn, warn_label);
                    settingsModel.showSettings(paramSaved,
                            paramFields,
                            selectedInference,
                            false);
                    saveParam();
                }
            }
        });

        box.getSelectionModel().select(0);

    }

    public void saveParam() {
        if (selectedInference == null || settingsModel == null) {
            return;
        }
        settingsModel.onSaveStrategy(selectedInference, paramFields, paramSaved);
        if (paramSaved.get()) {
            try {
                if (isRegression) {
                    double result = ((Number) resController.getMainManager()
                            .getConfigManager()
                            .getPackData()
                            .applyRegOperator(
                                    false,
                                    resController.getRetrived(),
                                    nome_feature.getText(),
                                    (Regression) selectedInference
                            ).getResult()).doubleValue();

                    DecimalFormat df = new DecimalFormat("#.##");
                    proto_value.setText(df.format(result));
                } else {
                    proto_value.setText(
                            resController.getMainManager().getConfigManager().getPackData().applyClasOperator(
                                    false,
                                    resController.getRetrived(),
                                    nome_feature.getText(),
                                    (Classification) selectedInference).getResult());
                }
            } catch (Exception e) {
                e.printStackTrace();
                proto_value.setText("none");
                warn_label.setVisible(true);
                setBadLabel(warn_label);
                warn_label.setText("Operatore non applicabile");
            }
        }
    }


    private void initCollapseBehaviour() {
        this.collapser = new Collapser(inference_container);
        collapser.collapseViewSection(c_btn);
    }

    public void collapseSection(MouseEvent mouseEvent) {
        collapser.collapseViewSection(c_btn);
    }


}
