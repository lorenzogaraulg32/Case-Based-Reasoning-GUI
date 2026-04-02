package cbr_multi.gui.experiment;

import cbr_multi.gui.ControllerGUI;
import cbrlib.packagedata.strategy.Strategy;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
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


    public void setFields(String nomeInferenza, Strategy strategy) {
        strategy_name.setText(nomeInferenza.trim());

        inferenceModel = new InferenceModel();
        inferenceModel.setStrategy(strategy);
        inferenceModel.setStrategyName(nomeInferenza.trim());

        showSettings(inference_param_container,
                warn_label,
                save_btn,
                inferenceModel.getInferenceParameterSaved(),
                inferenceModel.getMappaSettings(),
                inferenceModel.getStrategy()
        );

        check_box.selectedProperty().addListener((observable, oldValue, newValue) -> {
            inferenceModel.setConsidered(newValue);
            if (!inferenceModel.isConsidered()) {
                inference_param_container.setDisable(true);
                warn_label.setDisable(true);
                save_btn.setDisable(true);
            } else {
                inference_param_container.setDisable(false);
                warn_label.setDisable(false);
                save_btn.setDisable(false);
            }
        });

    }

    public void onSave() {
        if (inferenceModel.isConsidered()) {
            onSaveStrategy(
                    inferenceModel.getStrategy(),
                    inferenceModel.getMappaSettings(),
                    inferenceModel.getInferenceParameterSaved(),
                    warn_label,
                    save_btn);
        }
    }


    @Override
    public void init() {
    }

    @Override
    public void refresh() {

    }

    public InferenceModel getInferenceSettings() {
        return inferenceModel;
    }
}
