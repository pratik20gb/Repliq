package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.io.UncheckedIOException;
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

//        System.out.println("valid directory" + directory.toAbsolutePath())

        //FileScanner -> // Returns Map<Long, List<Path>> — Files grouped by size in bytes
        // Example: {5=[A.txt, B.txt, C.txt], 4=[D.txt, E.txt]}
        Map<Long,List<Path>> fileBySize;
        try {
            fileBySize = FileScanner.scan(directory);

        }catch (IOException | UncheckedIOException e){
            System.err.println("Cannot Scan directory: "+e.getMessage());
            System.exit(1);
            return;
        }

        //hashing -> // Returns Map<String, List<Path>> — Files grouped by SHA-256 hash
        // Example: {abc123=[A.txt, C.txt], def456=[D.txt, E.txt]}
        Map<String,List<Path>> filesByHash;
        try{
            filesByHash = FileHasher.groupByHash(fileBySize);
        }catch(NoSuchAlgorithmException e){
            System.err.println("SHA-256 unavailable.");
            System.exit(1);
            return;
        }


        // Returns List<List<Path>> — Byte-by-byte verified duplicate groups
        // Example: [[A.txt, C.txt], [D.txt, E.txt]]
        List<List<Path>> duplicateGroups = FileVerifier.findDuplicated(filesByHash);
//        System.out.println("Duplicate groups:" +  duplicateGroups);
        ScanReport.print(duplicateGroups);


    }
}