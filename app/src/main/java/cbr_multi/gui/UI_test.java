package cbr_multi.gui;

import javax.swing.*;
import java.io.OutputStream;
import java.io.PrintStream;

public class UI_test {


    private JTextArea GlobalLogArea;
    private JPanel panel1;
    private JLabel label1;

     public UI_test()
     {
         class CustomOutputStream extends OutputStream {
             private final JTextArea textArea;

             public CustomOutputStream(JTextArea textArea) {
                 this.textArea = textArea;
             }

             @Override
             public void write(int b) {
                 textArea.append(String.valueOf((char) b));
                 textArea.setCaretPosition(textArea.getDocument().getLength());
             }
         }

         System.setErr(new PrintStream(new CustomOutputStream(GlobalLogArea)));

     }


}
