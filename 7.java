import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class File {
    private String name;
    private String content;
    private Map<String, String> attributes;
    private String permissions;

    public File(String name, String content, String permissions) {
        this.name = name;
        this.content = content;
        this.attributes = new HashMap<>();
        this.permissions = permissions;
    }

    public String getName() {
        return name;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttribute(String key, String value) {
        attributes.put(key, value);
    }

    public String getPermissions() {
        return permissions;
    }

    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }
}

class Directory {
    private String name;
    private List<File> files;
    private List<Directory> subdirectories;
    private Map<String, String> attributes;
    private String permissions;

    public Directory(String name, String permissions) {
        this.name = name;
        this.files = new ArrayList<>();
        this.subdirectories = new ArrayList<>();
        this.attributes = new HashMap<>();
        this.permissions = permissions;
    }

    public String getName() {
        return name;
    }

    public List<File> getFiles() {
        return files;
    }

    public List<Directory> getSubdirectories() {
        return subdirectories;
    }

    public Map<String, String> getAttributes() {
        return attributes;
    }

    public void setAttribute(String key, String value) {
        attributes.put(key, value);
    }

    public String getPermissions() {
        return permissions;
    }

    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }

    public void addFile(File file) {
        files.add(file);
    }

    public void addDirectory(Directory directory) {
        subdirectories.add(directory);
    }
}
public class FileSystem {
    private Directory root;

    public FileSystem(String rootName, String permissions) {
        this.root = new Directory(rootName, permissions);
    }

    public Directory getRoot() {
        return root;
    }

    public void createFile(String path, String content, String permissions) {
        String[] parts = path.split("/");
        Directory current = root;

        for (int i = 0; i < parts.length - 1; i++) {
            String dirName = parts[i];
            Directory next = findDirectory(current, dirName);
            if (next == null) {
                next = new Directory(dirName, "rwx");
                current.addDirectory(next);
            }
            current = next;
        }

        File file = new File(parts[parts.length - 1], content, permissions);
        current.addFile(file);
    }

    public void createDirectory(String path, String permissions) {
        String[] parts = path.split("/");
        Directory current = root;

        for (String dirName : parts) {
            Directory next = findDirectory(current, dirName);
            if (next == null) {
                next = new Directory(dirName, permissions);
                current.addDirectory(next);
            }
            current = next;
        }
    }

    public File readFile(String path) {
        String[] parts = path.split("/");
        Directory current = root;

        for (int i = 0; i < parts.length - 1; i++) {
            String dirName = parts[i];
            Directory next = findDirectory(current, dirName);
            if (next == null) {
                throw new IllegalArgumentException("Directory not found: " + dirName);
            }
            current = next;
        }

        File file = findFile(current, parts[parts.length - 1]);
        if (file == null) {
            throw new IllegalArgumentException("File not found: " + parts[parts.length - 1]);
        }

        return file;
    }

    public void writeFile(String path, String content) {
        String[] parts = path.split("/");
        Directory current = root;

        for (int i = 0; i < parts.length - 1; i++) {
            String dirName = parts[i];
            Directory next = findDirectory(current, dirName);
            if (next == null) {
                throw new IllegalArgumentException("Directory not found: " + dirName);
            }
            current = next;
        }

        File file = findFile(current, parts[parts.length - 1]);
        if (file == null) {
            throw new IllegalArgumentException("File not found: " + parts[parts.length - 1]);
        }

        file.setContent(content);
    }

    public void moveFile(String sourcePath, String destinationPath) {
        File file = readFile(sourcePath);
        String[] parts = destinationPath.split("/");
        Directory current = root;

        for (int i = 0; i < parts.length - 1; i++) {
            String dirName = parts[i];
            Directory next = findDirectory(current, dirName);
            if (next == null) {
                next = new Directory(dirName, "rwx");
                current.addDirectory(next);
            }
            current = next;
        }

        current.addFile(file);
        deleteFile(sourcePath);
    }

    public void deleteFile(String path) {
        String[] parts = path.split("/");
        Directory current = root;

        for (int i = 0; i < parts.length - 1; i++) {
            String dirName = parts[i];
            Directory next = findDirectory(current, dirName);
            if (next == null) {
                throw new IllegalArgumentException("Directory not found: " + dirName);
            }
            current = next;
        }

        File file = findFile(current, parts[parts.length - 1]);
        if (file == null) {
            throw new IllegalArgumentException("File not found: " + parts[parts.length - 1]);
        }

        current.getFiles().remove(file);
    }

    private Directory findDirectory(Directory current, String name) {
        for (Directory dir : current.getSubdirectories()) {
            if (dir.getName().equals(name)) {
                return dir;
            }
        }
        return null;
    }

    private File findFile(Directory current, String name) {
        for (File file : current.getFiles()) {
            if (file.getName().equals(name)) {
                return file;
            }
        }
        return null;
    }
}
public class Main {
    public static void main(String[] args) {
        FileSystem fileSystem = new FileSystem("root", "rwx");

        // Create directories
        fileSystem.createDirectory("root/docs", "rwx");
        fileSystem.createDirectory("root/docs/reports", "rwx");

        // Create files
        fileSystem.createFile("root/docs/report.txt", "Initial content", "rw");
        fileSystem.createFile("root/docs/reports/summary.txt", "Summary content", "rw");

        // Read file
        File file = fileSystem.readFile("root/docs/report.txt");
        System.out.println("File content: " + file.getContent());

        // Write file
        fileSystem.writeFile("root/docs/report.txt", "Updated content");
        System.out.println("Updated file content: " + fileSystem.readFile("root/docs/report.txt").getContent());

        // Move file
        fileSystem.moveFile("root/docs/report.txt", "root/docs/reports/report.txt");
        System.out.println("Moved file content: " + fileSystem.readFile("root/docs/reports/report.txt").getContent());

        // Delete file
        fileSystem.deleteFile("root/docs/reports/report.txt");
        try {
            fileSystem.readFile("root/docs/reports/report.txt");
        } catch (IllegalArgumentException e) {
            System.out.println("File deleted: " + e.getMessage());
        }
    }
}