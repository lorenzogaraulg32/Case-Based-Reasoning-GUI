package cbr_multi.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;

public class MainPageController extends ControllerGUI {






    @FXML
    public void onMetadataSettingsButtonClick() {
        getNav().showMetadataSettings();
    }

    public void onNewCSVClick(MouseEvent mouseEvent) {
    }

    public void onNewConfigClick(MouseEvent mouseEvent) {
    }

    @Override
    public void init() {

    }
}
