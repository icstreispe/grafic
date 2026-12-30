package file;

import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class ExportArtIndex {
    public static void main(String[] args) throws Exception {
        String[] roots = {
//            "D:/SteamLibrary/steamapps/common/Civilization IV Colonization/Mods/WeThePeople/Assets",
//            "D:/SteamLibrary/steamapps/common/Civilization IV Colonization/Assets"
        };
        Set<String> allFiles = new TreeSet<>();
        for (String r : roots) {
            Path root = Paths.get(r);
            if (!Files.exists(root)) continue;
            try (Stream<Path> s = Files.walk(root)) {
                s.filter(Files::isRegularFile)
                 .map(p -> root.relativize(p).toString().replace("\\", "/"))
//                 .filter(f -> f.toLowerCase().endsWith(".nif") || f.toLowerCase().endsWith(".dds"))
                 .forEach(allFiles::add);
            }
        }
        Files.write(Paths.get("assets_files.txt"), allFiles);
        System.out.println("Exportate " + allFiles.size() + " fisiere in art_files.txt");
    }
}
