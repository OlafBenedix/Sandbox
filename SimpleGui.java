import java.awt.*;
import java.awt.event.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.swing.*;

public class SimpleGui {
    private JFrame mainFrame;
    private JTextField fileTextField;
    private JLabel fileTextFieldLabel;
    private JLabel outputLabel;
    private JTextArea outputTextArea;
    private JButton readButton;
    private SimpleGuiDialog enterGuessDialog;

    public void showSingleFrame(String titleText) {

        //frame: basic properties
        mainFrame = new JFrame(titleText);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(400, 300);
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
                showStatsFromFile(fileName);
            }
            else
                outputLabel.setText("file " + fileName + " does NOT exist!");
            if (enterGuessDialog.showDialog())
                IO.println("ready to add guess");
            else
                IO.println("guess would not be registered");
        });
        mainFrame.add(readButton);

        //add output via label
        outputLabel = new JLabel();
        mainFrame.add(outputLabel);

        //text area to display stats from file
        outputTextArea = new JTextArea(3, 20);
        outputTextArea.setText("Statistics for GuessHistory");
        outputTextArea.setEditable(false);
        //outputTextArea.setVisible(false);
        mainFrame.add(outputTextArea);

        //add Dialog which is a child element of this frame
        enterGuessDialog = new SimpleGuiDialog(mainFrame);

        mainFrame.setVisible(true);

        //CountryStreak.testMiscellaneous();//could be invoked by pushing button etc.
    }

    void showStatsFromFile(String file) {
        outputLabel.setText("file " + file + " exists.");
        fileTextField.setText("");

        //build GuessHistory 
        java.util.List<String> lines = null;
        try{
            lines = Files.readAllLines(Path.of(file));
        }
        catch (Exception e) {
            IO.println(e.getClass());
        }

        GuessHistory testGH = new GuessHistory("Test Player 2");
        for (String line:lines) {
            String[] parts = line.split(":");
            assert parts.length == 2 : "Line must have 2 parts separated by colon";
            LocalDate guessDate = LocalDate.parse((parts[0]).trim(), DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            if (guessDate != null && GuessingUtils.isCompressedGuessString((parts[1]).trim()) ) {
                String jitGuesses = GuessingUtils.transformCompressedToSimpleString((parts[1]).trim());
                for (int i = 0; i < jitGuesses.length(); i++)
                    testGH.addGuess(jitGuesses.charAt(i) == '*', guessDate);
            }
        }

        outputTextArea.setText(testGH.getBasicStatsAsString());

    }

    class SimpleGuiDialog extends JDialog{

        private boolean leaveStatus;

        private JPanel rootPanel;
        private JLabel inputLabel1;
        private JButton registerGuessButton;
        private JButton abortButton;

        SimpleGuiDialog(Frame parent) {
            super(parent, true);
            setSize(200, 100);
            setLocationRelativeTo(parent);
            initializeComponents();
        }

        private void initializeComponents() {
            inputLabel1 = new JLabel();
            inputLabel1.setText("register a recent Guess");
            registerGuessButton = new JButton("Register");
            registerGuessButton.addActionListener(e -> {leaveStatus = true; dispose();});
            abortButton = new JButton("Abort");
            abortButton.addActionListener(e -> {leaveStatus = false; dispose();});

            rootPanel = new JPanel(new BorderLayout());
            rootPanel.add(inputLabel1, BorderLayout.NORTH);
            rootPanel.add(registerGuessButton, BorderLayout.WEST);
            rootPanel.add(abortButton, BorderLayout.EAST);
            setContentPane(rootPanel);
        }

        private boolean showDialog() {
            leaveStatus = false;
            setVisible(true);
            return leaveStatus;
        }
    }
    
}