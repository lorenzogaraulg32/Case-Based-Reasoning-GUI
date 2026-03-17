package cbr_multi.gui.cambio_scene;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

public class AlertFactory {

    public static void infoAlert(String title, String header, String body) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(body);
        alert.getButtonTypes().setAll(ButtonType.OK);
        alert.getDialogPane().lookupButton(ButtonType.OK).requestFocus();
        alert.showAndWait();
    }


    public static boolean overrideAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Nuovo file");
        alert.setHeaderText("Stai perdendo le modifiche");
        alert.setContentText("Il nuovo file resettera' le modifiche alla configurazione attuale, vuoi continuare?");
        ButtonType continua = new ButtonType("Continua");
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(continua, annulla);
        alert.getDialogPane().lookupButton(annulla).requestFocus();
        return alert.showAndWait().orElse(annulla) == continua;
    }

    public static void incompatibleFileAlert() {
        Alert notification = new Alert(Alert.AlertType.ERROR);
        notification.setTitle("Errore");
        notification.setHeaderText("Il file selezionato non e' compatibile, sceglierne un altro");
        notification.showAndWait();
    }

    public static void invalidFileAlert(String type){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore file");
        alert.setHeaderText("Tipo di file non valido");
        alert.setContentText("Seleziona un file ." + type);
        alert.showAndWait();
    }
}
