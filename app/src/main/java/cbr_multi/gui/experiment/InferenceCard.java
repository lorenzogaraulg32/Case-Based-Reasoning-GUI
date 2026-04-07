package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbr_multi.gui.managers.MainManager;
import cbr_multi.gui.utility.SettingsModel;
import cbrlib.packagedata.strategy.Strategy;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class InferenceCard extends ControllerGUI {
    public VBox inference_param_container;
    public Button save_btn;
    public Label warn_label;
    public HBox card_container;
    public Label strategy_name;
    public CheckBox check_box;
    private InferenceModel inferenceModel;
    SettingsModel inferenceSettingsModel;
    MainManager mainManager;

    public void setFields(String nomeInferenza, Strategy strategy, MainManager mainManager) {
        //display nome strategia con tooltip
        strategy_name.setText(nomeInferenza.trim());
        Tooltip nomeCompleto = new Tooltip(nomeInferenza.trim());
        strategy_name.setTooltip(nomeCompleto);

        //init inferenceModel
        inferenceModel = new InferenceModel();
        inferenceModel.setStrategy(strategy);
        inferenceModel.setStrategyName(nomeInferenza.trim());

        //show settings
        inferenceSettingsModel = new SettingsModel(inference_param_container, save_btn, warn_label);
        inferenceSettingsModel.showSettings(inferenceModel.getInferenceParameterSaved(),
                inferenceModel.getMappaSettings(),
                inferenceModel.getStrategy(),
                true
        );

        //listener sul checkBox
        check_box.selectedProperty().addListener((observable, oldValue, newValue) -> {
            inferenceModel.setConsidered(newValue);
            warn_label.setVisible(newValue);
        });

    }

    public void onSave() {
        inferenceSettingsModel.onSaveStrategy(
                inferenceModel.getStrategy(),
                inferenceModel.getMappaSettings(),
                inferenceModel.getInferenceParameterSaved());
    }


    @Override
    public void init() {
        //pippo
    }

    @Override
    public void refresh() {
        //pluto
    }

    public InferenceModel getInferenceSettings() {
        return inferenceModel;
    }
}
