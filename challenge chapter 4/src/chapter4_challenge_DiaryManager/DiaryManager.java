package chapter4_challenge_DiaryManager;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class DiaryManager {
    private List<DiaryEntry> entries;
    private final String FILENAME = "diary_data.ser";

    public DiaryManager() {
        this.entries = new ArrayList<>();
        loadEntries();
    }

    public void addEntry(String title, String content) {
        entries.add(new DiaryEntry(title, content));
        saveEntries();
    }

    public void deleteEntry(int index) {
        if (index >= 0 && index < entries.size()) {
            entries.remove(index);
            saveEntries();
        }
    }

    public void updateEntry(int index, String newTitle, String newContent) {
        if (index >= 0 && index < entries.size()) {
            DiaryEntry entry = entries.get(index);
            entry.setTitle(newTitle);
            entry.setContent(newContent);
            saveEntries();
        }
    }

    public List<DiaryEntry> getEntries() {
        // Return sorted by date (newest first)
        return entries.stream()
                .sorted(Comparator.comparing(DiaryEntry::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    public List<DiaryEntry> searchEntries(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        return entries.stream()
                .filter(e -> e.getTitle().toLowerCase().contains(lowerKeyword) || 
                             e.getContent().toLowerCase().contains(lowerKeyword))
                .sorted(Comparator.comparing(DiaryEntry::getTimestamp).reversed())
                .collect(Collectors.toList());
    }

    private void saveEntries() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILENAME))) {
            oos.writeObject(entries);
        } catch (IOException e) {
            System.err.println("Error saving diary entries: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadEntries() {
        File file = new File(FILENAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                entries = (List<DiaryEntry>) ois.readObject();
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Error loading diary entries: " + e.getMessage());
                entries = new ArrayList<>();
            }
        }
    }
}