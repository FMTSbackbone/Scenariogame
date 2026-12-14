package quest;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScenarioParser {
    private static final Pattern ID_PATTERN = Pattern.compile("[\\p{L}\\p{N}_-]+");
    private static final Pattern REQUIRE_PATTERN = Pattern.compile(
            "^\\[(?:нужен|need)\\s*:\\s*([^\\]]+)\\]\\s*(.*)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private ScenarioParser() { }

    public static void parseFile(Path file, Scenario scenario) {
        String fname = file.getFileName().toString();
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            scenario.addError(fname + ": файл не в кодировке UTF-8. Пересохраните его как UTF-8.");
            return;
        } catch (IOException e) {
            scenario.addError(fname + ": не удалось прочитать файл (" + e.getMessage() + ").");
            return;
        }

        Scene current = null;
        int n = 0;
        for (String raw : lines) {
            n++;
            if (n == 1 && raw.startsWith("\uFEFF")) raw = raw.substring(1);
            String line = raw.trim();
            String where = fname + ", строка " + n;
            if (line.startsWith("//")) continue;
            if (line.startsWith("#")) {
                if (current != null) current.trimText();
                String id = line.substring(1).trim();
                current = new Scene(id, where);
                if (!ID_PATTERN.matcher(id).matches()) {
                    scenario.addError(where + ": некорректный id сцены \"" + id + "\" (разрешены буквы, цифры, _ и -).");
                } else if (!scenario.addScene(current)) {
                    scenario.addError(where + ": сцена с id \"" + id + "\" уже существует.");
                }
                continue;
            }
            if (line.startsWith("@")) {
                current = handleDirective(line, where, current, scenario);
                continue;
            }
            if (line.startsWith(">")) {
                if (current == null) {
                    scenario.addError(where + ": вариант выбора вне сцены.");
                    continue;
                }
                Choice c = parseChoice(line.substring(1).trim(), where, scenario);
                if (c != null) current.addChoice(c);
                continue;
            }
            if (current == null) {
                if (!line.isEmpty()) scenario.addError(where + ": текст вне сцены (перед ним нужна строка \"# id\").");
            } else current.addTextLine(line);
        }
        if (current != null) current.trimText();
    }

    private static Scene handleDirective(String line, String where, Scene current, Scenario scenario) {
        String body = line.substring(1);
        String key;
        String value;
        int colon = body.indexOf(':');
        if (colon < 0) {
            key = body.trim();
            value = "";
        } else {
            key = body.substring(0, colon).trim();
            value = body.substring(colon + 1).trim();
        }
        key = key.toLowerCase();
        if (key.equals("title")) scenario.setTitle(value);
        else if (key.equals("description")) scenario.setDescription(value);
        else if (key.equals("start")) scenario.setStartId(value);
        else if (key.equals("end") || key.equals("give")) {
            if (current == null) scenario.addError(where + ": директива @" + key + " вне сцены.");
            else if (key.equals("end")) current.setEnding(value.isEmpty() ? "Конец" : value);
            else if (value.isEmpty()) scenario.addError(where + ": после @give нужно указать название предмета.");
            else current.addItem(value);
        } else scenario.addError(where + ": неизвестная директива @" + key + ".");
        return current;
    }

    private static Choice parseChoice(String body, String where, Scenario scenario) {
        String required = null;
        Matcher m = REQUIRE_PATTERN.matcher(body);
        if (m.matches()) {
            required = m.group(1).trim();
            body = m.group(2).trim();
        }
        int arrow = body.lastIndexOf("->");
        if (arrow < 0) {
            scenario.addError(where + ": в варианте выбора нет \"->\" (формат: > Текст -> id_сцены).");
            return null;
        }
        String text = body.substring(0, arrow).trim();
        String target = body.substring(arrow + 2).trim();
        if (text.isEmpty() || target.isEmpty()) {
            scenario.addError(where + ": у варианта выбора пустой текст или не указана целевая сцена.");
            return null;
        }
        return new Choice(text, target, required, where);
    }
}
