package quest;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Scenario {
    private final String name;
    private final Path path;
    private String title;
    private String description = "";
    private String startId;
    private final Map<String, Scene> scenes = new LinkedHashMap<String, Scene>();
    private final List<String> errors = new ArrayList<String>();
    private final List<String> warnings = new ArrayList<String>();

    public Scenario(String name, Path path) {
        this.name = name;
        this.path = path;
    }

    public boolean addScene(Scene scene) {
        if (scenes.containsKey(scene.getId())) return false;
        scenes.put(scene.getId(), scene);
        return true;
    }

    public Scene getScene(String id) { return scenes.get(id); }
    public Map<String, Scene> getScenes() { return scenes; }
    public void addError(String message) { errors.add(message); }
    public void addWarning(String message) { warnings.add(message); }
    public List<String> getErrors() { return errors; }
    public List<String> getWarnings() { return warnings; }
    public boolean isValid() { return errors.isEmpty(); }
    public String getName() { return name; }
    public Path getPath() { return path; }
    public String getTitle() { return (title == null || title.isEmpty()) ? name : title; }
    public boolean hasTitle() { return title != null && !title.isEmpty(); }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStartId() { return startId; }
    public void setStartId(String startId) { this.startId = startId; }
}
