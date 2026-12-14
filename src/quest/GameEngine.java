package quest;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private final Scenario scenario;
    private final BufferedReader in;
    private final PrintStream out;
    private final List<String> inventory = new ArrayList<String>();

    public GameEngine(Scenario scenario, BufferedReader in, PrintStream out) {
        this.scenario = scenario;
        this.in = in;
        this.out = out;
    }

    public void play() throws IOException {
        out.println();
        out.println("==================== " + scenario.getTitle() + " ====================");
        if (!scenario.getDescription().isEmpty()) out.println(scenario.getDescription());
        out.println("(команды: номер варианта, i - инвентарь, h - помощь, q - выйти в меню)");
        Scene scene = scenario.getScene(scenario.getStartId());
        int steps = 0;
        while (true) {
            steps++;
            out.println();
            for (String line : scene.getTextLines()) out.println(line);
            for (String item : scene.getItems()) {
                if (!hasItem(item)) {
                    inventory.add(item);
                    out.println("  [+] Вы получили предмет: " + item);
                }
            }
            if (scene.isEnding()) {
                out.println();
                out.println("*** КОНЦОВКА: " + scene.getEndingTitle() + " ***");
                out.println("Пройдено сцен: " + steps);
                return;
            }
            List<Choice> available = new ArrayList<Choice>();
            out.println();
            for (Choice c : scene.getChoices()) {
                if (c.getRequiredItem() == null || hasItem(c.getRequiredItem())) {
                    available.add(c);
                    out.println("  " + available.size() + ". " + c.getText());
                } else out.println("  [закрыто] " + c.getText() + " (нужен предмет: " + c.getRequiredItem() + ")");
            }
            if (available.isEmpty()) {
                out.println();
                out.println("*** Дальше пути нет. История заканчивается здесь. ***");
                out.println("Пройдено сцен: " + steps);
                return;
            }
            Choice chosen = askChoice(available);
            if (chosen == null) return;
            Scene next = scenario.getScene(chosen.getTarget());
            if (next == null) {
                out.println("Ошибка сценария: нет сцены \"" + chosen.getTarget() + "\".");
                return;
            }
            scene = next;
        }
    }

    private Choice askChoice(List<Choice> available) throws IOException {
        while (true) {
            out.print("Ваш выбор: ");
            out.flush();
            String line = in.readLine();
            if (line == null) return null;
            line = line.trim().toLowerCase();
            if (line.equals("q") || line.equals("й")) {
                out.println("Выход из сценария.");
                return null;
            }
            if (line.equals("i") || line.equals("ш")) {
                printInventory();
                continue;
            }
            if (line.equals("h") || line.equals("?")) {
                out.println("Введите номер варианта и нажмите Enter. i - инвентарь, q - выйти в меню.");
                continue;
            }
            try {
                int number = Integer.parseInt(line);
                if (number >= 1 && number <= available.size()) return available.get(number - 1);
            } catch (NumberFormatException e) { }
            out.println("Введите число от 1 до " + available.size() + " (или i, h, q).");
        }
    }

    private void printInventory() {
        if (inventory.isEmpty()) out.println("Инвентарь пуст.");
        else out.println("Инвентарь: " + String.join(", ", inventory));
    }

    private boolean hasItem(String item) {
        for (String have : inventory) if (have.equalsIgnoreCase(item)) return true;
        return false;
    }
}
