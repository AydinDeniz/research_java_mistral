import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Node {
    private static final int ELECTION_TIMEOUT_MIN = 150;
    private static final int ELECTION_TIMEOUT_MAX = 300;

    private String id;
    private State state;
    private int currentTerm;
    private String votedFor;
    private List<LogEntry> log;
    private List<Node> peers;
    private Lock lock;
    private Random random;

    public Node(String id, List<Node> peers) {
        this.id = id;
        this.state = State.FOLLOWER;
        this.currentTerm = 0;
        this.votedFor = null;
        this.log = new ArrayList<>();
        this.peers = peers;
        this.lock = new ReentrantLock();
        this.random = new Random();
    }

    public void start() {
        new Thread(() -> {
            while (true) {
                lock.lock();
                try {
                    if (state == State.FOLLOWER) {
                        startElection();
                    }
                } finally {
                    lock.unlock();
                }
                try {
                    Thread.sleep(getElectionTimeout());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private int getElectionTimeout() {
        return ELECTION_TIMEOUT_MIN + random.nextInt(ELECTION_TIMEOUT_MAX - ELECTION_TIMEOUT_MIN);
    }

    private void startElection() {
        currentTerm++;
        votedFor = id;
        state = State.CANDIDATE;
        int voteCount = 1;

        for (Node peer : peers) {
            if (peer != this) {
                RequestVote request = new RequestVote(currentTerm, id, log.size(), log.isEmpty() ? -1 : log.get(log.size() - 1).getTerm());
                VoteResponse response = peer.requestVote(request);
                if (response.isVoteGranted()) {
                    voteCount++;
                }
            }
        }

        if (voteCount > peers.size() / 2) {
            state = State.LEADER;
            System.out.println("Node " + id + " elected as leader for term " + currentTerm);
        } else {
            state = State.FOLLOWER;
        }
    }

    public VoteResponse requestVote(RequestVote request) {
        lock.lock();
        try {
            if (request.getTerm() > currentTerm) {
                currentTerm = request.getTerm();
                votedFor = null;
            }
            if (request.getTerm() == currentTerm && (votedFor == null || votedFor.equals(request.getCandidateId()))) {
                votedFor = request.getCandidateId();
                return new VoteResponse(currentTerm, true);
            }
            return new VoteResponse(currentTerm, false);
        } finally {
            lock.unlock();
        }
    }

    public enum State {
        FOLLOWER,
        CANDIDATE,
        LEADER
    }
}

class LogEntry {
    private int term;
    private String command;

    public LogEntry(int term, String command) {
        this.term = term;
        this.command = command;
    }

    public int getTerm() {
        return term;
    }

    public String getCommand() {
        return command;
    }
}

class RequestVote {
    private int term;
    private String candidateId;
    private int lastLogIndex;
    private int lastLogTerm;

    public RequestVote(int term, String candidateId, int lastLogIndex, int lastLogTerm) {
        this.term = term;
        this.candidateId = candidateId;
        this.lastLogIndex = lastLogIndex;
        this.lastLogTerm = lastLogTerm;
    }

    public int getTerm() {
        return term;
    }

    public String getCandidateId() {
        return candidateId;
    }

    public int getLastLogIndex() {
        return lastLogIndex;
    }

    public int getLastLogTerm() {
        return lastLogTerm;
    }
}

class VoteResponse {
    private int term;
    private boolean voteGranted;

    public VoteResponse(int term, boolean voteGranted) {
        this.term = term;
        this.voteGranted = voteGranted;
    }

    public int getTerm() {
        return term;
    }

    public boolean isVoteGranted() {
        return voteGranted;
    }
}
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(new Node("Node1", nodes));
        nodes.add(new Node("Node2", nodes));
        nodes.add(new Node("Node3", nodes));
        nodes.add(new Node("Node4", nodes));
        nodes.add(new Node("Node5", nodes));

        for (Node node : nodes) {
            node.start();
        }
    }
}