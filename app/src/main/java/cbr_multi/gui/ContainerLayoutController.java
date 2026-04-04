package cbr_multi.gui;

import cbr_multi.gui.cambio_scene.MenuController;
import cbr_multi.gui.cambio_scene.Navigator;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

public class ContainerLayoutController extends ControllerGUI {

    @FXML
    private StackPane content;
    @FXML
    private MenuController menuController;

    @Override
    public void init() {

    }

    @Override
    public void refresh() {

    }

    @Override
    public void setNav(Navigator nav) {
        super.setNav(nav);
        menuController.setNav(nav);
        menuController.init();
    }

    public void setContent(Node node) {
        content.getChildren().setAll(node);
    }

    public MenuController getMenuController() {
        return menuController;
    }
}
