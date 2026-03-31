import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

class PeerNode {
    private String nodeId;
    private int port;
    private ServerSocket serverSocket;
    private Map<String, FileInfo> sharedFiles;
    private Map<String, PeerInfo> knownPeers;
    private Set<String> activeDownloads;
    private ExecutorService executorService;
    private volatile boolean running;
    private Timer heartbeatTimer;
    private String sharedDirectory;

    public PeerNode(int port, String sharedDirectory) throws IOException {
        this.port = port;
        this.nodeId = generateNodeId();
        this.sharedDirectory = sharedDirectory;
        this.serverSocket = new ServerSocket(port);
        this.sharedFiles = new ConcurrentHashMap<>();
        this.knownPeers = new ConcurrentHashMap<>();
        this.activeDownloads = ConcurrentHashMap.newKeySet();
        this.executorService = Executors.newFixedThreadPool(20);
        this.running = true;
        
        Files.createDirectories(Paths.get(sharedDirectory));
        indexSharedFiles();
        startHeartbeat();
    }

    private String generateNodeId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private void indexSharedFiles() {
        try {
            Files.walk(Paths.get(sharedDirectory))
                .filter(Files::isRegularFile)
                .forEach(path -> {
                    try {
                        File file = path.toFile();
                        String fileName = file.getName();
                        String fileHash = calculateFileHash(file);
                        FileInfo fileInfo = new FileInfo(fileName, file.length(), fileHash, path.toString());
                        sharedFiles.put(fileName, fileInfo);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String calculateFileHash(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        byte[] hashBytes = digest.digest();
        StringBuilder sb = new StringBuilder();
        for (byte b : hashBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public void start() {
        executorService.submit(() -> {
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    executorService.submit(() -> handleClient(clientSocket));
                } catch (IOException e) {
                    if (running) {
                        e.printStackTrace();
                    }
                }
            }
        });
        System.out.println("Peer Node " + nodeId + " started on port " + port);
    }

    private void handleClient(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             DataOutputStream dataOut = new DataOutputStream(socket.getOutputStream());
             DataInputStream dataIn = new DataInputStream(socket.getInputStream())) {

            String request = in.readLine();
            if (request == null) return;

            String[] parts = request.split("\\|");
            String command = parts[0];

            switch (command) {
                case "JOIN":
                    handleJoin(parts, out, socket);
                    break;
                case "SEARCH":
                    handleSearch(parts, out);
                    break;
                case "DOWNLOAD":
                    handleDownload(parts, dataOut);
                    break;
                case "HEARTBEAT":
                    handleHeartbeat(parts, out);
                    break;
                case "LEAVE":
                    handleLeave(parts, out);
                    break;
                case "GET_PEERS":
                    handleGetPeers(out);
                    break;
                case "FILE_LIST":
                    handleFileList(out);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleJoin(String[] parts, PrintWriter out, Socket socket) {
        String joiningNodeId = parts[1];
        int joiningPort = Integer.parseInt(parts[2]);
        String joiningHost = socket.getInetAddress().getHostAddress();

        PeerInfo peerInfo = new PeerInfo(joiningNodeId, joiningHost, joiningPort);
        knownPeers.put(joiningNodeId, peerInfo);

        out.println("JOIN_ACK|" + nodeId + "|" + port);
        
        String peerList = knownPeers.values().stream()
            .filter(p -> !p.nodeId.equals(joiningNodeId))
            .map(p -> p.nodeId + ":" + p.host + ":" + p.port)
            .collect(Collectors.joining(","));
        
        if (!peerList.isEmpty()) {
            out.println("PEER_LIST|" + peerList);
        }

        System.out.println("Node " + joiningNodeId + " joined the network");
    }

    private void handleSearch(String[] parts, PrintWriter out) {
        String query = parts[1].toLowerCase();
        List<FileInfo> results = sharedFiles.values().stream()
            .filter(f -> f.fileName.toLowerCase().contains(query))
            .collect(Collectors.toList());

        if (results.isEmpty()) {
            out.println("SEARCH_RESULT|0");
        } else {
            out.println("SEARCH_RESULT|" + results.size());
            for (FileInfo file : results) {
                out.println(nodeId + "|" + port + "|" + file.fileName + "|" + file.fileSize + "|" + file.fileHash);
            }
        }
    }

    private void handleDownload(String[] parts, DataOutputStream dataOut) throws IOException {
        String fileName = parts[1];
        FileInfo fileInfo = sharedFiles.get(fileName);

        if (fileInfo == null) {
            dataOut.writeUTF("ERROR|File not found");
            return;
        }

        File file = new File(fileInfo.filePath);
        if (!file.exists()) {
            dataOut.writeUTF("ERROR|File not accessible");
            return;
        }

        dataOut.writeUTF("OK|" + file.length());
        
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                dataOut.write(buffer, 0, bytesRead);
            }
            dataOut.flush();
        }

        System.out.println("Sent file: " + fileName);
    }

    private void handleHeartbeat(String[] parts, PrintWriter out) {
        String senderId = parts[1];
        if (knownPeers.containsKey(senderId)) {
            knownPeers.get(senderId).updateLastSeen();
        }
        out.println("HEARTBEAT_ACK|" + nodeId);
    }

    private void handleLeave(String[] parts, PrintWriter out) {
        String leavingNodeId = parts[1];
        knownPeers.remove(leavingNodeId);
        out.println("LEAVE_ACK");
        System.out.println("Node " + leavingNodeId + " left the network");
    }

    private void handleGetPeers(PrintWriter out) {
        String peerList = knownPeers.values().stream()
            .map(p -> p.nodeId + ":" + p.host + ":" + p.port)
            .collect(Collectors.joining(","));
        out.println("PEERS|" + peerList);
    }

    private void handleFileList(PrintWriter out) {
        out.println("FILES|" + sharedFiles.size());
        for (FileInfo file : sharedFiles.values()) {
            out.println(file.fileName + "|" + file.fileSize + "|" + file.fileHash);
        }
    }

    public void joinNetwork(String bootstrapHost, int bootstrapPort) {
        try (Socket socket = new Socket(bootstrapHost, bootstrapPort);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println("JOIN|" + nodeId + "|" + port);

            String response = in.readLine();
            if (response != null && response.startsWith("JOIN_ACK")) {
                String[] parts = response.split("\\|");
                String bootstrapNodeId = parts[1];
                int bootstrapNodePort = Integer.parseInt(parts[2]);
                knownPeers.put(bootstrapNodeId, new PeerInfo(bootstrapNodeId, bootstrapHost, bootstrapNodePort));
                System.out.println("Successfully joined network via " + bootstrapNodeId);
            }

            String peerListResponse = in.readLine();
            if (peerListResponse != null && peerListResponse.startsWith("PEER_LIST")) {
                String[] parts = peerListResponse.split("\\|");
                if (parts.length > 1) {
                    String[] peers = parts[1].split(",");
                    for (String peer : peers) {
                        String[] peerParts = peer.split(":");
                        if (peerParts.length == 3) {
                            String peerId = peerParts[0];
                            String peerHost = peerParts[1];
                            int peerPort = Integer.parseInt(peerParts[2]);
                            knownPeers.put(peerId, new PeerInfo(peerId, peerHost, peerPort));
                        }
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Failed to join network: " + e.getMessage());
        }
    }

    public List<SearchResult> searchFile(String query) {
        List<SearchResult> allResults = new ArrayList<>();
        
        List<FileInfo> localResults = sharedFiles.values().stream()
            .filter(f -> f.fileName.toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
        
        for (FileInfo file : localResults) {
            allResults.add(new SearchResult(nodeId, "localhost", port, file));
        }

        List<Future<List<SearchResult>>> futures = new ArrayList<>();
        for (PeerInfo peer : knownPeers.values()) {
            futures.add(executorService.submit(() -> searchOnPeer(peer, query)));
        }

        for (Future<List<SearchResult>> future : futures) {
            try {
                allResults.addAll(future.get(5, TimeUnit.SECONDS));
            } catch (Exception