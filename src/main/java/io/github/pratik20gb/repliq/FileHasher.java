package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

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
}
