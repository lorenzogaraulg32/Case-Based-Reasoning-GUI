package cbr_multi.gui;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.managers.MainManager;
import cbrlib.packagedata.strategy.Strategy;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Orientation;
import javafx.scene.control.*;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;


/**
 * Superclasse per tutti i controller, definisce variabili comuni e comportamenti comuni da implementare
 */
public abstract class ControllerGUI {

    private Navigator nav;
    private MainManager mainManager;


    //viene eseguito dal navigator una sola volta qunado carica la scena
    public abstract void init();

    public abstract void refresh();



    /*---------------------------------/
              GESTIONE GRAFICA
    /---------------------------------*/
    //todo: potenzialmente isolare

    public static void setGoodLabel(Label label) {
        label.getStyleClass().removeAll("good", "bad");
        label.getStyleClass().add("good");
    }

    public static void setBadLabel(Label label) {
        label.getStyleClass().removeAll("good", "bad");
        label.getStyleClass().add("bad");
    }

    public static void addVerticalBlackSeparator(HBox table) {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("vertical_black");
        separator.setMaxHeight(Double.MAX_VALUE);
        table.getChildren().add(separator);
    }

    public static void addHorizontalBlackSeparator(VBox table) {
        Separator separator = new Separator(Orientation.HORIZONTAL);
        separator.getStyleClass().add("horizontal_black");
        table.getChildren().add(separator);
    }

    public static void addHorizontalWhiteSeparator(VBox table) {
        Separator separator = new Separator(Orientation.HORIZONTAL);
        separator.getStyleClass().add("horizontal_white");
        table.getChildren().add(separator);
    }

    public static void addVerticalWhiteSeparator(HBox table) {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("vertical_white");
        table.getChildren().add(separator);
    }

    //blocca lo scrolling verticale e abilita quello orizzontale
    public static void horizontalScrollingEnabler(ScrollPane scroll) {
        scroll.addEventFilter(ScrollEvent.SCROLL, event -> {
            double delta = event.getDeltaY();
            if (delta == 0) return;

            double current = scroll.getHvalue();
            double range = scroll.getHmax() - scroll.getHmin();

            if (range <= 0) return;

            double step = 0.05;
            double newValue = current - Math.signum(delta) * step;

            newValue = Math.max(scroll.getHmin(), Math.min(scroll.getHmax(), newValue));
            scroll.setHvalue(newValue);

            event.consume();
        });

    }



    /*---------------------------------/
             GETTER E SETTER
    /---------------------------------*/

    public Navigator getNav() {
        return this.nav;
    }

    public void setNav(Navigator nav) {
        this.nav = nav;
    }

    public MainManager getMainManager() {
        return mainManager;
    }

    public void setMainManager(MainManager mainManager) {
        this.mainManager = mainManager;
    }


}
