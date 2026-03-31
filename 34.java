import java.io.*;
import java.net.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.util.*;

class P2PNode {
    private DatagramSocket socket;
    private KeyPair keyPair;
    private Map<String, PublicKey> userKeys;

    public P2PNode(int port) throws Exception {
        socket = new DatagramSocket(port);
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        keyPair = keyGen.generateKeyPair();
        userKeys = new HashMap<>();
    }

    public void start() {
        new Thread(() -> {
            try {
                while (true) {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    String message = new String(packet.getData(), 0, packet.getLength());
                    System.out.println("Received: " + message);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void sendMessage(String message, String recipientIP, int recipientPort) throws Exception {
        byte[] encryptedMessage = encryptMessage(message, recipientIP);
        DatagramPacket packet = new DatagramPacket(encryptedMessage, encryptedMessage.length, InetAddress.getByName(recipientIP), recipientPort);
        socket.send(packet);
    }

    private byte[] encryptMessage(String message, String recipientIP) throws Exception {
        PublicKey recipientPublicKey = userKeys.get(recipientIP);
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, recipientPublicKey);
        return cipher.doFinal(message.getBytes());
    }

    public void exchangeKeys(String recipientIP, int recipientPort) throws Exception {
        byte[] publicKeyBytes = keyPair.getPublic().getEncoded();
        DatagramPacket packet = new DatagramPacket(publicKeyBytes, publicKeyBytes.length, InetAddress.getByName(recipientIP), recipientPort);
        socket.send(packet);

        byte[] buffer = new byte[1024];
        DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
        socket.receive(receivePacket);
        byte[] receivedKeyBytes = receivePacket.getData();
        PublicKey receivedPublicKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(receivedKeyBytes));
        userKeys.put(recipientIP, receivedPublicKey);
    }

    public static void main(String[] args) throws Exception {
        P2PNode node1 = new P2PNode(5000);
        P2PNode node2 = new P2PNode(5001);

        node1.start();
        node2.start();

        node1.exchangeKeys("localhost", 5001);
        node2.exchangeKeys("localhost", 5000);

        node1.sendMessage("Hello from Node 1!", "localhost", 5001);
        node2.sendMessage("Hello from Node 2!", "localhost", 5000);
    }
}