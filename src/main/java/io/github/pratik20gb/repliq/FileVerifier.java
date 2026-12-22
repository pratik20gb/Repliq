package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FileVerifier {
    public static boolean areIdentical(Path first, Path second) throws IOException {
        return Files.mismatch(first, second) == -1;
    }

    public static List<List<Path>> findDuplicated(
            Map<String, List<Path>> filesByHash
    ) {
        List<List<Path>> duplicateGroups = new ArrayList<>();
        for (List<Path> group : filesByHash.values()) {
            List<Path> remaining = new ArrayList<>(group);
            //loop 2:select reference and repeat verification
            while (remaining.size() > 1) {
                Path reference = remaining.remove(0);
                List<Path> verified = new ArrayList<>();
                verified.add(reference);
                //loop 3 : compare individual files
                for (int i = 0; i < remaining.size(); i++) {
                    Path candidate = remaining.get(i);
                    try {
                        if (areIdentical(reference, candidate)) {
                            verified.add(candidate);
                            remaining.remove(i);
                            i--;
                        }
                    } catch (IOException e) {
                        System.err.println("Cannot Compare: " + candidate);
                    }
                }
                if (verified.size() > 1) {
                    duplicateGroups.add(verified);
                }
            }
        }
        return duplicateGroups;
    }
}
