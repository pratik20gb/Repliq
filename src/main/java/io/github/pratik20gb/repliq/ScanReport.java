package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ScanReport {
    public static void print(List<List<Path>> duplicateGroups){
        long redundantFiles = 0;
        long potentialSavings = 0;
        for(List<Path> group:duplicateGroups){
            int extraCopies = group.size()-1;
            redundantFiles +=extraCopies;
            try {
                long fileSize = Files.size(group.get(0));
                potentialSavings += fileSize *extraCopies;
            }catch (IOException e){
                System.err.println("Cannot calculate size: "+ group.get(0));
            }
        }
        System.out.println("\n  REPLIQ / SCAN REPORT");
        System.out.println("  --------------------------------------");

        System.out.printf("  %-24s %12d%n", "Duplicate groups", duplicateGroups.size());
        System.out.printf("  %-24s %12d%n", "Redundant files", redundantFiles);
        System.out.printf("  %-24s %12s%n", "Potential savings", formatBytes(potentialSavings));

        System.out.println("  --------------------------------------");
        if (duplicateGroups.isEmpty()) {
            System.out.println("\n  No duplicate files found.");
            return;
        }
        int groupNumber = 1;

        for (List<Path> group : duplicateGroups) {

            System.out.printf("%n  GROUP %02d | %d files%n",
                    groupNumber, group.size());

            for (Path file : group) {
                System.out.println("    " + file);
            }

            groupNumber++;
        }
        System.out.println("\n  --------------------------------------");
        System.out.println("  Scan complete. No files modified.");
    }
    private static String formatBytes(long bytes) {
        double size = bytes;
        String[] units ={"B","KiB","MiB","GiB","TiB","PiB","EiB"};
        int index= 0;
        while(size>=1024 && index<units.length-1){
            size/=1024;
            index++;
        }
        return String.format(java.util.Locale.ROOT,"%.2f %s",size,units[index]);

    }
}
