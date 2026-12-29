import java.awt.*;
import java.awt.event.*;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.*;

public class SimpleGui {
    private JFrame mainFrame;
    private JTextField fileTextField;
    private JLabel fileTextFieldLabel;
    private JLabel outputLabel;
    private JButton readButton;

    public void showSingleFrame(String titleText) {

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
        //fileTextField.addActionListener(e -> fileTextField.setBackground(Color.PINK));
        fileTextField.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                fileTextField.setText("");
                fileTextField.setForeground(Color.BLACK);
            }
        });
        mainFrame.add(fileTextField);

        //add button
        readButton = new JButton("do it!");
        readButton.addActionListener(e -> {
            IO.println("Push the button!");
            String fileName = fileTextField.getText();
            if (Files.exists(Path.of(fileName))) {
                readButton.setEnabled(false);
                readButton.setBackground(Color.GREEN);
                outputLabel.setText("file " + fileName + " exists.");
                fileTextField.setText("");
            }
            else
                outputLabel.setText("file " + fileName + " does NOT exist!");
        });
        mainFrame.add(readButton);

        //add output via label
        outputLabel = new JLabel();
        mainFrame.add(outputLabel);

        mainFrame.setVisible(true);

        //CountryStreak.testMiscellaneous();//shouldbe invoked by pushing button
    }

    // private void fileTextFieldMouseClicked(MouseEvent e) {


    // }
}
