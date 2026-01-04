package chapter4_challenge_DiaryManager;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class Main extends JFrame {

    private DiaryManager diaryManager;
    private DefaultListModel<DiaryEntry> listModel;
    private JList<DiaryEntry> entryList;
    private JTextArea contentArea;
    private JTextField titleField;
    private JTextField searchField;

    public Main() {
        diaryManager = new DiaryManager();
        
        setTitle("My Personal Diary - Chapter 4");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Toolbar (Top) ---
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton addButton = new JButton("New Entry");
        JButton saveButton = new JButton("Save Changes");
        JButton deleteButton = new JButton("Delete");
        
        searchField = new JTextField(15);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Show All");

        toolBar.add(addButton);
        toolBar.add(saveButton);
        toolBar.add(deleteButton);
        toolBar.addSeparator();
        toolBar.add(new JLabel("Search: "));
        toolBar.add(searchField);
        toolBar.add(searchButton);
        toolBar.add(refreshButton);

        add(toolBar, BorderLayout.NORTH);

        // --- Split Pane (Center) ---
        // Left: List of entries
        listModel = new DefaultListModel<>();
        entryList = new JList<>(listModel);
        entryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(entryList);
        listScrollPane.setPreferredSize(new Dimension(250, 0));

        // Right: Editor (Title + Content)
        JPanel editorPanel = new JPanel(new BorderLayout());
        titleField = new JTextField();
        titleField.setBorder(BorderFactory.createTitledBorder("Title"));
        
        contentArea = new JTextArea();
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScrollPane = new JScrollPane(contentArea);
        contentScrollPane.setBorder(BorderFactory.createTitledBorder("Content"));

        editorPanel.add(titleField, BorderLayout.NORTH);
        editorPanel.add(contentScrollPane, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScrollPane, editorPanel);
        splitPane.setDividerLocation(250);
        add(splitPane, BorderLayout.CENTER);

        // --- Event Listeners ---

        // Load initial data
        refreshList(diaryManager.getEntries());

        // Selection Listener
        entryList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    DiaryEntry selected = entryList.getSelectedValue();
                    if (selected != null) {
                        titleField.setText(selected.getTitle());
                        contentArea.setText(selected.getContent());
                        titleField.setEditable(true);
                        contentArea.setEditable(true);
                    } else {
                        titleField.setText("");
                        contentArea.setText("");
                        titleField.setEditable(false);
                        contentArea.setEditable(false);
                    }
                }
            }
        });

        // Add Button
        addButton.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Enter Title:");
            if (title != null && !title.trim().isEmpty()) {
                diaryManager.addEntry(title, "");
                refreshList(diaryManager.getEntries());
                // Select the new entry (it's at the top because of sorting)
                entryList.setSelectedIndex(0);
            }
        });

        // Save Button (Updates the currently selected entry)
        saveButton.addActionListener(e -> {
            int selectedIndex = entryList.getSelectedIndex();
            if (selectedIndex != -1) {
                DiaryEntry selectedEntry = listModel.getElementAt(selectedIndex);
                diaryManager.updateEntry(diaryManager.getEntries().indexOf(selectedEntry), titleField.getText(), contentArea.getText());
                refreshList(diaryManager.getEntries());
                entryList.setSelectedIndex(selectedIndex); // Reselect
                JOptionPane.showMessageDialog(this, "Entry Saved!");
            } else {
                JOptionPane.showMessageDialog(this, "No entry selected to save.");
            }
        });

        // Delete Button
        deleteButton.addActionListener(e -> {
            DiaryEntry selected = entryList.getSelectedValue();
            if (selected != null) {
                int confirm = JOptionPane.showConfirmDialog(this, 
                        "Are you sure you want to delete this entry?", 
                        "Confirm Delete", JOptionPane.YES_NO_OPTION);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    // Find index in the main list
                    int index = diaryManager.getEntries().indexOf(selected);
                    diaryManager.deleteEntry(index);
                    refreshList(diaryManager.getEntries());
                }
            }
        });

        // Search Button
        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (!keyword.isEmpty()) {
                refreshList(diaryManager.searchEntries(keyword));
            }
        });

        // Show All Button
        refreshButton.addActionListener(e -> {
            searchField.setText("");
            refreshList(diaryManager.getEntries());
        });
        
        // Initial state
        titleField.setEditable(false);
        contentArea.setEditable(false);
    }

    private void refreshList(List<DiaryEntry> entries) {
        listModel.clear();
        for (DiaryEntry entry : entries) {
            listModel.addElement(entry);
        }
    }

    public static void main(String[] args) {
        try {
            // Set System Look and Feel for better aesthetics
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}