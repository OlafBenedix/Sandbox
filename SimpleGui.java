import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class SimpleGui {
    private JFrame mainFrame;

    public void showStaticFrame(String titleText) {

        mainFrame = new JFrame(titleText);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(500, 300);
        mainFrame.setLocation(500, 300);
        mainFrame.setVisible(true);

        //CountryStreak.testMiscellaneous();//shouldbe invoked by pushing button
    }
}
