import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.security.SecureRandom;
import java.util.Base64;

public class AESFileUtility {

    private static final String ALGORITHM = "AES";
    private static final int KEY_SIZE = 128;

    public static void main(String[] args) {
        String inputFilePath = "path/to/input/file.txt";
        String encryptedFilePath = "path/to/encrypted/file.enc";
        String decryptedFilePath = "path/to/decrypted/file.txt";
        String password = "userPassword";

        try {
            // Generate key from password
            SecretKey secretKey = generateKeyFromPassword(password);

            // Encrypt file
            encryptFile(inputFilePath, encryptedFilePath, secretKey);
            System.out.println("File encrypted successfully!");

            // Decrypt file
            decryptFile(encryptedFilePath, decryptedFilePath, secretKey);
            System.out.println("File decrypted successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static SecretKey generateKeyFromPassword(String password) throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(KEY_SIZE, new SecureRandom(password.getBytes()));
        SecretKey secretKey = keyGenerator.generateKey();
        return new SecretKeySpec(secretKey.getEncoded(), ALGORITHM);
    }

    private static void encryptFile(String inputFilePath, String outputFilePath, SecretKey secretKey) throws Exception {
        doCrypto(Cipher.ENCRYPT_MODE, inputFilePath, outputFilePath, secretKey);
    }

    private static void decryptFile(String inputFilePath, String outputFilePath, SecretKey secretKey) throws Exception {
        doCrypto(Cipher.DECRYPT_MODE, inputFilePath, outputFilePath, secretKey);
    }

    private static void doCrypto(int cipherMode, String inputFilePath, String outputFilePath, SecretKey secretKey) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(cipherMode, secretKey);

        try (FileInputStream inputStream = new FileInputStream(inputFilePath);
             FileOutputStream outputStream = new FileOutputStream(outputFilePath)) {

            byte[] inputBytes = inputStream.readAllBytes();
            byte[] outputBytes = cipher.doFinal(inputBytes);
            outputStream.write(outputBytes);
        }
    }
}