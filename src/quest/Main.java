package quest;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, "UTF-8");
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        Path root = findScenariosFolder(args);
        out.println("Текстовый квест - менеджер сценариев");
        out.println("Папка сценариев: " + root.toAbsolutePath());
        while (true) {
            List<Scenario> list = ScenarioLoader.scan(root);
            printMenu(list, out);
            out.print("Выберите сценарий (номер, r - обновить, 0 - выход): ");
            out.flush();
            String line = in.readLine();
            if (line == null) return;
            line = line.trim().toLowerCase();
            if (line.equals("0") || line.equals("q")) {
                out.println("До свидания!");
                return;
            }
            if (line.equals("r") || line.isEmpty()) continue;
            int number;
            try {
                number = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                out.println("Введите номер сценария из списка.");
                continue;
            }
            if (number < 1 || number > list.size()) {
                out.println("Нет сценария с таким номером.");
                continue;
            }
            Scenario chosen = list.get(number - 1);
            if (!chosen.isValid()) {
                out.println();
                out.println("Сценарий \"" + chosen.getTitle() + "\" нельзя запустить, в нём ошибки:");
                for (String err : chosen.getErrors()) out.println("  ! " + err);
                continue;
            }
            if (!chosen.getWarnings().isEmpty()) {
                out.println();
                out.println("Предупреждения по сценарию (запуск возможен):");
                for (String w : chosen.getWarnings()) out.println("  ? " + w);
            }
            new GameEngine(chosen, in, out).play();
        }
    }

    private static void printMenu(List<Scenario> list, PrintStream out) {
        out.println();
        out.println("-------- Доступные сценарии --------");
        if (list.isEmpty()) out.println("(в папке пока нет сценариев - положите туда файл .txt или папку с файлами .txt)");
        for (int i = 0; i < list.size(); i++) {
            Scenario sc = list.get(i);
            StringBuilder sb = new StringBuilder();
            sb.append(i + 1).append(". ").append(sc.getTitle());
            if (sc.isValid()) {
                sb.append("  [сцен: ").append(sc.getScenes().size()).append(", концовок: ").append(ScenarioValidator.countEndings(sc)).append("]");
                if (!sc.getWarnings().isEmpty()) sb.append("  (предупреждений: ").append(sc.getWarnings().size()).append(")");
            } else sb.append("  [ОШИБКА: ошибок ").append(sc.getErrors().size()).append("]");
            out.println(sb.toString());
            if (sc.isValid() && !sc.getDescription().isEmpty()) out.println("     " + sc.getDescription());
        }
        out.println("------------------------------------");
    }

    private static Path findScenariosFolder(String[] args) {
        if (args.length > 0) return Paths.get(args[0]);
        Path local = Paths.get("scenarios");
        if (local.toFile().isDirectory()) return local;
        try {
            File jar = new File(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File beside = new File(jar.getParentFile(), "scenarios");
            if (beside.isDirectory()) return beside.toPath();
        } catch (Exception e) { }
        return local;
    }
}
