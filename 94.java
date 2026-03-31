import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.Base64;

public class EncryptionHelper {

    private String algorithm;
    private SecretKey secretKey;

    public EncryptionHelper(String propertiesFilePath) throws IOException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Paths.get(propertiesFilePath))) {
            properties.load(input);
        }

        algorithm = properties.getProperty("encryption.algorithm");
        String keyString = properties.getProperty("encryption.key");

        // Generate a key based on the provided string
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(128); // or 192, 256 based on your key length
        SecretKey originalKey = keyGen.generateKey();
        byte[] encodedKey = originalKey.getEncoded();
        SecretKeySpec keySpec = new SecretKeySpec(keyString.getBytes(), "AES");

        secretKey = keySpec;
    }

    public byte[] encrypt(byte[] data) throws Exception {
        Cipher cipher = Cipher.getInstance(algorithm);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return cipher.doFinal(data);
    }

    public byte[] decrypt(byte[] encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance(algorithm);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        return cipher.doFinal(encryptedData);
    }

    public static void main(String[] args) {
        try {
            EncryptionHelper helper = new EncryptionHelper("application.properties");

            String originalData = "Hello, Siemens!";
            byte[] encryptedData = helper.encrypt(originalData.getBytes());
            System.out.println("Encrypted: " + Base64.getEncoder().encodeToString(encryptedData));

            byte[] decryptedData = helper.decrypt(encryptedData);
            System.out.println("Decrypted: " + new String(decryptedData));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}