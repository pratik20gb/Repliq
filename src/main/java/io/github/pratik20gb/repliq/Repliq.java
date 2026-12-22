package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class Repliq {

    static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: repliq <directory>");
            System.exit(2);
            return;
        }
        Path directory = Paths.get(args[0]);

        if (!Files.exists(directory)) {
            System.err.println("Path does not exist or is inaccessible.");
            System.exit(1);
            return;
        }
        if (!Files.isDirectory(directory)) {
            System.err.println("not a directory");
            System.exit(1);
            return;
        }

//        System.out.println("valid directory" + directory.toAbsolutePath());

        Map<Long, List<Path>> fileBySize = new HashMap<>();


        try (Stream<Path> paths = Files.walk(directory)) {
            paths.filter(path -> Files.isRegularFile(path))
                    .forEach(path -> {
                        try {
                            long size = Files.size(path);
                            fileBySize.computeIfAbsent(size, k -> new ArrayList<>()).add(path);
                        } catch (IOException e) {
                            System.err.println("Cannot read size: " + path);
                        }
                    });
        } catch (IOException e) {
            System.err.println("Cannot scan directory: " + e.getMessage());
            System.exit(1);
        }
        fileBySize.entrySet().removeIf(
                entry -> entry.getValue().size() < 2
        );

        Map<String, List<Path>> filesByHash = new HashMap<>();
        for (List<Path> group : fileBySize.values()) {
            for (Path file : group) {
                try {
                    String hash = FileHasher.calculateHash(file);
                    filesByHash.computeIfAbsent(hash, k -> new ArrayList<>())
                            .add(file);
                } catch (IOException e) {
                    System.err.println("Cannot hash file: " + file);
                } catch (NoSuchAlgorithmException e) {
                    System.err.println("SHA-256 unavailable.");
                    System.exit(1);
                }
            }
        }
        filesByHash.entrySet().removeIf(
                entry -> entry.getValue().size() < 2
        );
        List<List<Path>> duplicateGroups = new ArrayList<>();
        //loop 1 outermost verification loop : picking hash group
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
                        if (FileVerifier.areIdentical(reference, candidate)) {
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
        System.out.println(duplicateGroups);


    }
}