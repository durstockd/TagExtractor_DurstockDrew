import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class TagExtractorApp extends JFrame {
    private JTextArea outputArea;
    private JButton openFileButton, openStopWordsButton, extractButton, saveButton;
    private File textFile, stopWordsFile;
    private Map<String, Integer> wordFrequency = new TreeMap<>();
    private Set<String> stopWords = new HashSet<>();

    public TagExtractorApp() {
        setTitle("Tag Extractor");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        openFileButton = new JButton("Open Text File");
        openStopWordsButton = new JButton("Open Stop Words");
        extractButton = new JButton("Extract Tags");
        saveButton = new JButton("Save Results");
        topPanel.add(openFileButton);
        topPanel.add(openStopWordsButton);
        topPanel.add(extractButton);
        topPanel.add(saveButton);

        add(topPanel, BorderLayout.NORTH);

        outputArea = new JTextArea();
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        openFileButton.addActionListener(e -> chooseTextFile());
        openStopWordsButton.addActionListener(e -> chooseStopWords());
        extractButton.addActionListener(e -> extractTags());
        saveButton.addActionListener(e -> saveResults());
    }

    private void chooseTextFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            textFile = chooser.getSelectedFile();
            outputArea.setText("Text File: " + textFile.getName() + "\n");
        }
    }

    private void chooseStopWords() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            stopWordsFile = chooser.getSelectedFile();
            loadStopWords();
            outputArea.append("Stop Words File: " + stopWordsFile.getName() + "\n");
        }
    }

    private void loadStopWords() {
        stopWords.clear();
        try (Scanner in = new Scanner(stopWordsFile)) {
            while (in.hasNextLine()) {
                stopWords.add(in.nextLine().trim().toLowerCase());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading stop words");
        }
    }

    private void extractTags() {
        if (textFile == null || stopWords.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select files first");
            return;
        }
        wordFrequency.clear();
        try (Scanner in = new Scanner(textFile)) {
            while (in.hasNext()) {
                String word = in.next().toLowerCase().replaceAll("[^a-z]", "");
                if (word.isEmpty() || stopWords.contains(word)) continue;
                wordFrequency.put(word, wordFrequency.getOrDefault(word, 0) + 1);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error reading file");
        }

        outputArea.append("\nTags and Frequencies:\n");
        for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
            outputArea.append(entry.getKey() + ": " + entry.getValue() + "\n");
        }
    }

    private void saveResults() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File saveFile = chooser.getSelectedFile();
            try (PrintWriter out = new PrintWriter(saveFile)) {
                for (Map.Entry<String, Integer> entry : wordFrequency.entrySet()) {
                    out.println(entry.getKey() + ": " + entry.getValue());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving file");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TagExtractorApp().setVisible(true));
    }
}