package quest;

import java.util.ArrayList;
import java.util.List;

public class Scene {
    private final String id;
    private final String location;
    private final List<String> textLines = new ArrayList<String>();
    private final List<Choice> choices = new ArrayList<Choice>();
    private final List<String> items = new ArrayList<String>();
    private String endingTitle;

    public Scene(String id, String location) {
        this.id = id;
        this.location = location;
    }

    public void addTextLine(String line) { textLines.add(line); }
    public void addChoice(Choice c) { choices.add(c); }
    public void addItem(String item) { items.add(item); }
    public void setEnding(String title) { this.endingTitle = title; }

    public void trimText() {
        while (!textLines.isEmpty() && textLines.get(0).isEmpty()) textLines.remove(0);
        while (!textLines.isEmpty() && textLines.get(textLines.size() - 1).isEmpty()) textLines.remove(textLines.size() - 1);
    }

    public String getId() { return id; }
    public String getLocation() { return location; }
    public List<String> getTextLines() { return textLines; }
    public List<Choice> getChoices() { return choices; }
    public List<String> getItems() { return items; }
    public String getEndingTitle() { return endingTitle; }
    public boolean isEnding() { return endingTitle != null; }
}
