package cbr_multi.gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class Gui extends Component {

    public File opendialogfile()
    {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new File("./app"));

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION)
        {
            File selectedFile = fileChooser.getSelectedFile();
            System.out.println("Selected file: " + selectedFile.getAbsolutePath());
            return selectedFile;
        }

        return null;
    }





}
