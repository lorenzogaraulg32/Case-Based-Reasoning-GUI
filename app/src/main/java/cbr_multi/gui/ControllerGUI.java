package cbr_multi.gui;

import cbr_multi.gui.Manager.ConfigManager;
import cbr_multi.gui.cambio_scene.Navigator;

public abstract class ControllerGUI {

    private Navigator nav;
    private ConfigManager configManager;



    /*---------------------------------/
               METODI ASTRATTI
    /---------------------------------*/

    public abstract void init();

    public abstract void refresh();


    /*---------------------------------/
              METODI CONCRETI
    /---------------------------------*/


    /*---------------------------------/
             GETTER E SETTER
    /---------------------------------*/

    public void setNav(Navigator nav) {
        this.nav = nav;
    }

    public Navigator getNav() {
        return this.nav;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public void setConfigManager(ConfigManager configManager) {
        this.configManager = configManager;
    }
}
