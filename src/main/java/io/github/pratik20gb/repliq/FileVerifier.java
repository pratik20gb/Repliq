package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileVerifier {
    public static boolean areIdentical(Path first,Path second) throws IOException {
        return Files.mismatch(first,second)==-1;
    }
}
