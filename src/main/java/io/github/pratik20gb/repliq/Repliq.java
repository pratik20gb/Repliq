package io.github.pratik20gb.repliq;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class Repliq {

    public static void main(String[] args) {
       if(args.length!=1){
           System.err.println("Usage: repliq <directory>");
           System.exit(2);
           return;
       }
       Path directory = Paths.get(args[0]);

       if(!Files.exists(directory)){
           System.err.println("Path does not exist or is inaccessible.");
           System.exit(1);
           return;
       }
       if(!Files.isDirectory(directory)){
           System.err.println("not a directory");
           System.exit(1);
           return;
       }

       System.out.println("valid directory" + directory.toAbsolutePath());

       Map<Long,List<Path>> fileBySize = new HashMap<>();


       try(Stream<Path> paths = Files.walk(directory)){
           paths.filter(path->Files.isRegularFile(path))
                   .forEach(path->{
                       try{
                       long size = Files.size(path);
                       fileBySize.computeIfAbsent(size,k->new ArrayList<>()).add(path);
                       }catch(IOException e){
                           System.err.println("Cannot read size: " + path);
                       }
                   });
       }catch (IOException e){
           System.err.println("Cannot scan directory: " + e.getMessage());
           System.exit(1);
       }
       fileBySize.entrySet().removeIf(
               entry->entry.getValue().size()<2
       );
        System.out.println(fileBySize);

    }
}