import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class CommandServer {

    public static void main(String[] args) {
        int port = 12345; // Port number
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is listening on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try (InputStream input = socket.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(input));
                 OutputStream output = socket.getOutputStream();
                 PrintWriter writer = new PrintWriter(output, true)) {

                String command;
                while ((command = reader.readLine()) != null) {
                    System.out.println("Received command: " + command);
                    String result = executeCommand(command);
                    writer.println(result);
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            } finally {
                try {
                    socket.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        }

        private String executeCommand(String command) {
            StringBuilder output = new StringBuilder();
            try {
                Process process = Runtime.getRuntime().exec(command);
                process.waitFor();

                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }

                reader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            } catch (Exception ex) {
                output.append("Error executing command: ").append(ex.getMessage());
            }
            return output.toString();
        }
    }
}
import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class CommandClient {

    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 12345;

        try (Socket socket = new Socket(hostname, port);
             InputStream input = socket.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(input));
             OutputStream output = socket.getOutputStream();
             PrintWriter writer = new PrintWriter(output, true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to the server. Enter commands (type 'exit' to quit):");
            String command;
            while (!(command = scanner.nextLine()).equalsIgnoreCase("exit")) {
                writer.println(command);
                String response;
                while ((response = reader.readLine()) != null) {
                    System.out.println(response);
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}