package cbr_multi.gui;

import cbr_multi.gui.appState.AppState;
import cbr_multi.gui.cambio_scene.Navigator;

public abstract class ControllerGUI {

    private Navigator nav;
    private AppState appState;


    public abstract void init() ;



    public void setNav(Navigator nav) {
        this.nav = nav;
    }

    public Navigator getNav() {
        return this.nav;
    }

    public AppState getAppState() {
        return appState;
    }

    public void setAppState(AppState appState) {
        this.appState = appState;
    }
}
