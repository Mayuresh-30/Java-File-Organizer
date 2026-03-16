
import java.io.IOException;
import java.nio.file.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileOrganizer {

    private static final Map <String, String> categories = new HashMap<>();

    static {
        categories.put(".jpg", "images");
        categories.put(".png", "images");
        categories.put(".pdf", "documents");
        categories.put(".docx", "documents");
        categories.put(".mp4", "videos");
        categories.put(".avi", "videos");
        categories.put(".mkv", "videos");
        categories.put(".exe", "apps");
    }
    
    static String getCategory(String filename){
        int index = filename.lastIndexOf(".");
        if(index == -1) return "others";
        
        String extension = filename.substring(index).toLowerCase();
        return categories.getOrDefault(extension, "others");
    }

    private static String generateTimeStamp(Path file) throws IOException {

        Instant instant = Files.getLastModifiedTime(file).toInstant();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'_'HH-mm-ss")
                .withZone(ZoneId.systemDefault());

        return formatter.format(instant);
    }

    private static void moveFile(Path file, Path targetDirectory) {
        try {

            Thread.sleep(2000);

            String filename = file.getFileName().toString();
            String category = getCategory(filename);

            Path categoryPath = targetDirectory.resolve(category);

            Files.createDirectories(categoryPath);

            String timestamp = generateTimeStamp(file);

            String newName = timestamp + "_" + filename;
            Path targetPath = categoryPath.resolve(newName);

            Files.move(file, targetPath, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Moved: " + file.getFileName() + " to " + targetPath);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            e.printStackTrace();    
        }
    }

    public static void watchDirectory(Path source, Path target) throws Exception {

        boolean running = true;

        WatchService watchService = FileSystems.getDefault().newWatchService();

        source.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

        ExecutorService executor = Executors.newFixedThreadPool(4);

        System.out.println("Watching directory: " + source.toString());

        while (running) { 
            WatchKey key = watchService.take();

            for(WatchEvent<?> event : key.pollEvents()) {
                WatchEvent.Kind<?> kind = event.kind();
                 if (kind == StandardWatchEventKinds.ENTRY_CREATE) {

                    Path filename = (Path) event.context();

                    Path filePath = source.resolve(filename);

                    executor.submit(() -> moveFile(filePath, target));

                }
            }
            if(!key.reset()){
                break;
            }
        }
    }

    private static void scanExistingFiles(Path source, Path target) throws IOException {

    try (DirectoryStream<Path> stream = Files.newDirectoryStream(source)) {

        for (Path file : stream) {

            if (Files.isRegularFile(file)) {
                moveFile(file, target);
            }

        }
    }
}

     public static void main(String[] args) throws Exception {

        //some initial testing 
        Path source = Paths.get("tests");
        Path target = Paths.get("sortedFiles");
        scanExistingFiles(source, target);
        //you can change the source and target paths as per your requirement

       

        //scan existing files in the directory and move them to the target directory

        // scanExistingFiles(source, target);
        //scan new file in the directory and move them to the target directory

        watchDirectory(source, target);
    }
}
