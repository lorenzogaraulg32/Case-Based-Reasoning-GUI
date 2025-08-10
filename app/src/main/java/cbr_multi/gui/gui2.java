package cbr_multi.gui;

import javax.swing.*;
import java.awt.*;

public class gui2 {

    public JFrame frame1;

    public JPanel panel1;


    public gui2()
    {
        this.frame1 = new JFrame("pippo");
        this.frame1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame1.setSize(1000,1000);
        this.frame1.setVisible(true);


        this.panel1 = new JPanel();
        this.panel1.setLayout(null);
        this.frame1.add(this.panel1);

        this.panel1.setBackground(Color.red);

    }






}
