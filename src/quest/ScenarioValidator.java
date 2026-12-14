package quest;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ScenarioValidator {
    private ScenarioValidator() { }

    public static void validate(Scenario sc) {
        Map<String, Scene> scenes = sc.getScenes();
        if (scenes.isEmpty()) {
            sc.addError("В сценарии нет ни одной сцены (сцена начинается со строки \"# id\").");
            return;
        }
        if (sc.getStartId() == null || sc.getStartId().isEmpty()) sc.setStartId(scenes.keySet().iterator().next());
        boolean startOk = scenes.containsKey(sc.getStartId());
        if (!startOk) sc.addError("Стартовая сцена \"" + sc.getStartId() + "\" не найдена.");

        Set<String> obtainable = new HashSet<String>();
        for (Scene s : scenes.values()) for (String item : s.getItems()) obtainable.add(item.toLowerCase());

        for (Scene s : scenes.values()) {
            for (Choice c : s.getChoices()) {
                if (!scenes.containsKey(c.getTarget())) sc.addError(c.getLocation() + ": вариант \"" + c.getText() + "\" ведёт в несуществующую сцену \"" + c.getTarget() + "\".");
                if (c.getRequiredItem() != null && !obtainable.contains(c.getRequiredItem().toLowerCase())) sc.addWarning(c.getLocation() + ": для варианта нужен предмет \"" + c.getRequiredItem() + "\", но ни одна сцена его не выдаёт.");
            }
            if (s.isEnding() && !s.getChoices().isEmpty()) sc.addWarning(s.getLocation() + ": сцена \"" + s.getId() + "\" помечена как концовка, её варианты выбора будут проигнорированы.");
            if (!s.isEnding() && s.getChoices().isEmpty()) sc.addWarning(s.getLocation() + ": сцена \"" + s.getId() + "\" - тупик (нет вариантов выбора и нет @end).");
        }
        if (!startOk) return;

        Set<String> reachable = new HashSet<String>();
        Deque<String> queue = new ArrayDeque<String>();
        queue.add(sc.getStartId());
        reachable.add(sc.getStartId());
        while (!queue.isEmpty()) {
            Scene s = scenes.get(queue.poll());
            if (s == null || s.isEnding()) continue;
            for (Choice c : s.getChoices()) if (scenes.containsKey(c.getTarget()) && reachable.add(c.getTarget())) queue.add(c.getTarget());
        }
        int endings = 0;
        for (Scene s : scenes.values()) {
            if (!reachable.contains(s.getId())) sc.addWarning(s.getLocation() + ": сцена \"" + s.getId() + "\" недостижима из стартовой.");
            else if (s.isEnding()) endings++;
        }
        if (endings == 0) sc.addWarning("Из стартовой сцены не достижима ни одна концовка (@end).");
    }

    public static int countEndings(Scenario sc) {
        int n = 0;
        for (Scene s : sc.getScenes().values()) if (s.isEnding()) n++;
        return n;
    }
}
