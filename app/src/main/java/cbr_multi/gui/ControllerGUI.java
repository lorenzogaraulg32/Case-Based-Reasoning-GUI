package cbr_multi.gui;

import cbr_multi.gui.cambio_scene.Navigator;
import cbr_multi.gui.managers.MainManager;


/**
 * Superclasse per tutti i controller, definisce variabili comuni e comportamenti comuni da implementare
 */

public abstract class ControllerGUI {

    private Navigator nav;
    private MainManager mainManager;


    public abstract void init();

    public abstract void refresh();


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
