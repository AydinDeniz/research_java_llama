import java.util.*;

// Virtual file system class
class VirtualFileSystem {
    private Map<String, File> files;
    private Map<String, Directory> directories;

    public VirtualFileSystem() {
        this.files = new HashMap<>();
        this.directories = new HashMap<>();
        createRootDirectory();
    }

    private void createRootDirectory() {
        Directory rootDirectory = new Directory("root", null);
        directories.put("root", rootDirectory);
    }

    public void createFile(String fileName, String directoryName) {
        Directory directory = directories.get(directoryName);
        if (directory != null) {
            File file = new File(fileName, directory);
            files.put(fileName, file);
            directory.addFile(file);
        }
    }

    public void createDirectory(String directoryName, String parentDirectoryName) {
        Directory parentDirectory = directories.get(parentDirectoryName);
        if (parentDirectory != null) {
            Directory directory = new Directory(directoryName, parentDirectory);
            directories.put(directoryName, directory);
            parentDirectory.addDirectory(directory);
        }
    }

    public void moveFile(String fileName, String sourceDirectoryName, String targetDirectoryName) {
        Directory sourceDirectory = directories.get(sourceDirectoryName);
        Directory targetDirectory = directories.get(targetDirectoryName);
        if (sourceDirectory != null && targetDirectory != null) {
            File file = sourceDirectory.getFile(fileName);
            if (file != null) {
                sourceDirectory.removeFile(file);
                targetDirectory.addFile(file);
            }
        }
    }

    public void readFile(String fileName, String directoryName) {
        Directory directory = directories.get(directoryName);
        if (directory != null) {
            File file = directory.getFile(fileName);
            if (file != null) {
                System.out.println(file.getContent());
            }
        }
    }

    public void writeFile(String fileName, String directoryName, String content) {
        Directory directory = directories.get(directoryName);
        if (directory != null) {
            File file = directory.getFile(fileName);
            if (file != null) {
                file.setContent(content);
            }
        }
    }
}

// File class
class File {
    private String name;
    private Directory directory;
    private String content;
    private Map<String, Boolean> permissions;

    public File(String name, Directory directory) {
        this.name = name;
        this.directory = directory;
        this.content = "";
        this.permissions = new HashMap<>();
        permissions.put("read", true);
        permissions.put("write", true);
        permissions.put("execute", false);
    }

    public String getName() {
        return name;
    }

    public Directory getDirectory() {
        return directory;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Map<String, Boolean> getPermissions() {
        return permissions;
    }
}

// Directory class
class Directory {
    private String name;
    private Directory parentDirectory;
    private List<File> files;
    private List<Directory> directories;

    public Directory(String name, Directory parentDirectory) {
        this.name = name;
        this.parentDirectory = parentDirectory;
        this.files = new ArrayList<>();
        this.directories = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public Directory getParentDirectory() {
        return parentDirectory;
    }

    public List<File> getFiles() {
        return files;
    }

    public List<Directory> getDirectories() {
        return directories;
    }

    public void addFile(File file) {
        files.add(file);
    }

    public void removeFile(File file) {
        files.remove(file);
    }

    public void addDirectory(Directory directory) {
        directories.add(directory);
    }

    public void removeDirectory(Directory directory) {
        directories.remove(directory);
    }

    public File getFile(String fileName) {
        for (File file : files) {
            if (file.getName().equals(fileName)) {
                return file;
            }
        }
        return null;
    }
}

public class Main {
    public static void main(String[] args) {
        VirtualFileSystem fileSystem = new VirtualFileSystem();
        fileSystem.createDirectory("dir1", "root");
        fileSystem.createDirectory("dir2", "root");
        fileSystem.createFile("file1.txt", "dir1");
        fileSystem.createFile("file2.txt", "dir2");
        fileSystem.writeFile("file1.txt", "dir1", "Hello, world!");
        fileSystem.readFile("file1.txt", "dir1");
        fileSystem.moveFile("file1.txt", "dir1", "dir2");
        fileSystem.readFile("file1.txt", "dir2");
    }
}