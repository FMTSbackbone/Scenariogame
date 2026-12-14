package quest;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class ScenarioLoader {
    private ScenarioLoader() { }

    public static List<Scenario> scan(Path root) throws IOException {
        List<Scenario> result = new ArrayList<Scenario>();
        if (!Files.isDirectory(root)) return result;

        List<Path> entries = new ArrayList<Path>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(root)) {
            for (Path p : stream) entries.add(p);
        }
        Collections.sort(entries, new Comparator<Path>() {
            @Override
            public int compare(Path a, Path b) {
                return a.getFileName().toString().compareToIgnoreCase(b.getFileName().toString());
            }
        });

        for (Path p : entries) {
            String fileName = p.getFileName().toString();
            if (fileName.startsWith("_") || fileName.startsWith(".")) continue;
            if (Files.isDirectory(p)) result.add(loadFolder(p, fileName));
            else if (isTxt(p)) {
                Scenario sc = new Scenario(stripExtension(fileName), p);
                ScenarioParser.parseFile(p, sc);
                ScenarioValidator.validate(sc);
                result.add(sc);
            }
        }
        return result;
    }

    private static Scenario loadFolder(Path folder, String name) throws IOException {
        List<Path> files = new ArrayList<Path>();
        try (Stream<Path> walk = Files.walk(folder)) {
            walk.filter(Files::isRegularFile).filter(ScenarioLoader::isTxt).forEach(files::add);
        }
        Collections.sort(files);
        Scenario sc = new Scenario(name, folder);
        if (files.isEmpty()) {
            sc.addError("В папке нет ни одного файла .txt.");
            return sc;
        }
        for (Path f : files) ScenarioParser.parseFile(f, sc);
        ScenarioValidator.validate(sc);
        return sc;
    }

    private static boolean isTxt(Path p) {
        return p.getFileName().toString().toLowerCase().endsWith(".txt");
    }
    private static String stripExtension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}
