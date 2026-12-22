package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class FileScanner {
    public static Map<Long, List<Path>> scan(Path directory) throws IOException {
        Map<Long, List<Path>> fileBySize = new HashMap<>();
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.filter(path -> Files.isRegularFile(path))
                    .forEach(path -> {
                        try{
                            long size = Files.size(path);
                            fileBySize.computeIfAbsent(size,k->new ArrayList<>()).add(path);
                        }catch (IOException e){
                            System.err.println("Cannot read size: " + path);
                        }
                    });

        }
        fileBySize.entrySet().removeIf(
                entry->entry.getValue().size()<2
        );
        return fileBySize;

    }
}
