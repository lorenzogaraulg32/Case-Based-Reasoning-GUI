package cbr_multi.gui;

import cbr_multi.gui.cambio_scene.MenuController;
import cbr_multi.gui.cambio_scene.Navigator;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class MainLayoutController extends ControllerGUI {

    @FXML
    public HBox menu;
    @FXML
    private StackPane content;
    @FXML
    private MenuController menuController;

    @Override
    public void init() {

    }

    @Override
    public void setNav(Navigator nav) {
        super.setNav(nav);
        menuController.setNav(nav);
    }

    public void setContent(Node node) {
        content.getChildren().setAll(node);
    }

    public MenuController getMenuController() {
        return menuController;
    }
}
