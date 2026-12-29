import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class SimpleGui {
    private JFrame mainFrame;
    private JTextField fileTextField;
    private JLabel fileTextFieldLabel;
    private JButton readButton;

    public void showStaticFrame(String titleText) {

        //frame: basic properties
        mainFrame = new JFrame(titleText);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(500, 300);
        mainFrame.setLocation(500, 300);
        mainFrame.setLayout(new FlowLayout());

        //add label
        fileTextFieldLabel = new JLabel("read data from file: ");
        fileTextFieldLabel.setToolTipText("relative path to working directory expected");
        mainFrame.add(fileTextFieldLabel);

        //add text field
        fileTextField = new JTextField("working directory/",10);
        fileTextField.setBackground(Color.WHITE);
        fileTextField.setForeground(Color.GRAY);
        mainFrame.add(fileTextField);

        //add button
        readButton = new JButton("do it!");
        mainFrame.add(readButton);

        mainFrame.setVisible(true);

        //CountryStreak.testMiscellaneous();//shouldbe invoked by pushing button
    }
}
