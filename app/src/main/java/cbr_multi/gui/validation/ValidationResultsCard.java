package cbr_multi.gui.validation;

import javafx.scene.control.Label;

public class ValidationResultsCard {
    public Label nome_label;
    public Label f1_score;
    public Label sensitivity;
    public Label precision;

    public void setFields(String nome, String precision, String sensitivity, String f1_score) {
        this.nome_label.setText(nome);
        this.precision.setText(precision);
        this.sensitivity.setText(sensitivity);
        this.f1_score.setText(f1_score);
    }
}
