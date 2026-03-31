import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.Key;
import java.util.Properties;

public class EncryptionHelper {

    private static final String PROPERTIES_FILE = "application.properties";
    private static final String ALGORITHM_PROPERTY = "encryption.algorithm";
    private static final String KEY_PROPERTY = "encryption.key";

    private String algorithm;
    private Key key;

    public EncryptionHelper() throws IOException {
        loadProperties();
    }

    private void loadProperties() throws IOException {
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(Paths.get(PROPERTIES_FILE))) {
            properties.load(in);
        }
        algorithm = properties.getProperty(ALGORITHM_PROPERTY);
        String keyString = properties.getProperty(KEY_PROPERTY);
        key = new SecretKeySpec(keyString.getBytes(), algorithm.split("/")[0]);
    }

    public byte[] encrypt(byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance(algorithm);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return cipher.doFinal(data);
    }

    public byte[] decrypt(byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance(algorithm);
        cipher.init(Cipher.DECRYPT_MODE, key);
        return cipher.doFinal(data);
    }

    public static void main(String[] args) throws Exception {
        EncryptionHelper helper = new EncryptionHelper();
        byte[] data = "Hello, World!".getBytes();
        byte[] encrypted = helper.encrypt(data);
        System.out.println("Encrypted: " + new String(encrypted));
        byte[] decrypted = helper.decrypt(encrypted);
        System.out.println("Decrypted: " + new String(decrypted));
    }
}