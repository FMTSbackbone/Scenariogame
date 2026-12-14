package quest;

/**
 * Один вариант выбора в сцене.
 * Хранит текст варианта, id сцены, куда он ведёт,
 * и (необязательно) предмет, который нужен игроку, чтобы вариант был доступен.
 */
public class Choice {
    private final String text;
    private final String target;
    private final String requiredItem;
    private final String location;

    public Choice(String text, String target, String requiredItem, String location) {
        this.text = text;
        this.target = target;
        this.requiredItem = requiredItem;
        this.location = location;
    }

    public String getText() { return text; }
    public String getTarget() { return target; }
    public String getRequiredItem() { return requiredItem; }
    public String getLocation() { return location; }
}
