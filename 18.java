import java.io.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.security.*;
import java.security.spec.*;

// CloudStorage class
class CloudStorage {
    private Map<String, byte[]> storage;
    private SecretKey encryptionKey;

    public CloudStorage() {
        storage = new HashMap<>();
        encryptionKey = generateEncryptionKey();
    }

    public void uploadFile(String fileName, byte[] fileData) {
        byte[] encryptedData = encrypt(fileData, encryptionKey);
        storage.put(fileName, encryptedData);
    }

    public byte[] downloadFile(String fileName) {
        byte[] encryptedData = storage.get(fileName);
        if (encryptedData != null) {
            return decrypt(encryptedData, encryptionKey);
        } else {
            return null;
        }
    }

    public void deleteFile(String fileName) {
        storage.remove(fileName);
    }

    private SecretKey generateEncryptionKey() {
        KeyGenerator keyGen;
        try {
            keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(128);
            return keyGen.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private byte[] encrypt(byte[] data, SecretKey key) {
        Cipher cipher;
        try {
            cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return cipher.doFinal(data);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | IllegalBlockSizeException | BadPaddingException e) {
            throw new RuntimeException(e);
        }
    }

    private byte[] decrypt(byte[] data, SecretKey key) {
        Cipher cipher;
        try {
            cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, key);
            return cipher.doFinal(data);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException | IllegalBlockSizeException | BadPaddingException e) {
            throw new RuntimeException(e);
        }
    }
}

// Authentication class
class Authentication {
    private Map<String, String> users;

    public Authentication() {
        users = new HashMap<>();
    }

    public void registerUser(String username, String password) {
        users.put(username, password);
    }

    public boolean authenticateUser(String username, String password) {
        return users.containsKey(username) && users.get(username).equals(password);
    }
}

// CloudStorageAPI class
class CloudStorageAPI {
    private CloudStorage storage;
    private Authentication authentication;

    public CloudStorageAPI() {
        storage = new CloudStorage();
        authentication = new Authentication();
    }

    public void uploadFile(String username, String password, String fileName, byte[] fileData) {
        if (authentication.authenticateUser(username, password)) {
            storage.uploadFile(fileName, fileData);
        } else {
            throw new RuntimeException("Invalid username or password");
        }
    }

    public byte[] downloadFile(String username, String password, String fileName) {
        if (authentication.authenticateUser(username, password)) {
            return storage.downloadFile(fileName);
        } else {
            throw new RuntimeException("Invalid username or password");
        }
    }

    public void deleteFile(String username, String password, String fileName) {
        if (authentication.authenticateUser(username, password)) {
            storage.deleteFile(fileName);
        } else {
            throw new RuntimeException("Invalid username or password");
        }
    }
}

public class Main {
    public static void main(String[] args) {
        CloudStorageAPI api = new CloudStorageAPI();
        api.authentication.registerUser("user1", "password1");
        api.uploadFile("user1", "password1", "file1.txt", "Hello, World!".getBytes());
        byte[] fileData = api.downloadFile("user1", "password1", "file1.txt");
        System.out.println(new String(fileData));
        api.deleteFile("user1", "password1", "file1.txt");
    }
}