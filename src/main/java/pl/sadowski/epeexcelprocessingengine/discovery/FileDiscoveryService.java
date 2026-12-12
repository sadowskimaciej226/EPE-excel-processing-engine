package pl.sadowski.epeexcelprocessingengine.discovery;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

@Service
public class FileDiscoveryService {

    private final List<Path> inputDirectories;

    FileDiscoveryService(@Value("${app.input-dirs}") List<Path> inputDirectories) {
        this.inputDirectories = inputDirectories.stream()
                .map(path -> Path.of(path.toUri()))
                .toList();
    }

    public List<Path> findExcelFiles() {
        List<Path> files = new ArrayList<>();
        for (Path directory : inputDirectories) {
            if (!Files.isDirectory(directory)) {
                continue;
            }
            try (Stream<Path> paths = Files.list(directory)) {
                addExcelFileToFiles(paths, files);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return files;
    }

    private static void addExcelFileToFiles(Stream<Path> paths, List<Path> files) {
        List<Path> excelFiles = paths.filter(Files::isRegularFile)
                .filter(path -> path.toString()
                        .toLowerCase(Locale.ROOT)
                        .endsWith(".xlsx"))
                .filter(path -> !path.getFileName().toString()
                        .startsWith("~$"))
                .toList();
        files.addAll(excelFiles);
    }
}
