package chapter4_challenge_DiaryManager;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DiaryEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    private LocalDateTime timestamp;
    private String title;
    private String content;

    public DiaryEntry(String title, String content) {
        this.timestamp = LocalDateTime.now();
        this.title = title;
        this.content = content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "[" + timestamp.format(formatter) + "] " + title;
    }
}