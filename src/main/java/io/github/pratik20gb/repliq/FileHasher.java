package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class FileHasher {
    public static MessageDigest createDigest() throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-256");
    }
    public static String calculateHash(Path path)throws IOException ,NoSuchAlgorithmException {
        MessageDigest digest = createDigest();
        try (InputStream input = Files.newInputStream(path);){
            byte[] buffer = new byte[8192];
            int bytesRead;
            //-1 means EOF
            while ((bytesRead = input.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        byte[] hash = digest.digest();

        String hexHash =HexFormat.of().formatHex(hash);
        return hexHash;
    }
    public static Map<String , List<Path>> groupByHash(
            Map<Long,List<Path>> fileBySize
    )throws NoSuchAlgorithmException{
        Map<String , List<Path>> filesByHash = new HashMap<>();
        for(List<Path> group:fileBySize.values()){
            for(Path file:group){
                try{
                    String hash = calculateHash(file);
                    filesByHash.computeIfAbsent(hash,k->new ArrayList<>()).add(file);
                }catch (IOException e){
                    System.err.println("Cannot hash file: "+ file);
                }
            }
        }
        filesByHash.entrySet().removeIf(
                entry->entry.getValue().size()<2
        );
        return filesByHash;
    }
}
