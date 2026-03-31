import java.util.ArrayList;
import java.util.List;

class Qubit {
    boolean state; // Simplified representation of a qubit state (0 or 1)

    public Qubit(boolean state) {
        this.state = state;
    }

    public void applyGate(QuantumGate gate) {
        this.state = gate.apply(this.state);
    }

    public boolean getState() {
        return state;
    }
}

interface QuantumGate {
    boolean apply(boolean state);
}

class XGate implements QuantumGate {
    @Override
    public boolean apply(boolean state) {
        return !state; // Flip the state
    }
}

class QuantumCircuit {
    private List<Qubit> qubits;

    public QuantumCircuit(int numQubits) {
        this.qubits = new ArrayList<>();
        for (int i = 0; i < numQubits; i++) {
            qubits.add(new Qubit(false)); // Initialize all qubits to state 0
        }
    }

    public void applyGate(int qubitIndex, QuantumGate gate) {
        if (qubitIndex >= 0 && qubitIndex < qubits.size()) {
            qubits.get(qubitIndex).applyGate(gate);
        }
    }

    public void visualize() {
        for (int i = 0; i < qubits.size(); i++) {
            System.out.println("Qubit " + i + ": " + (qubits.get(i).getState() ? "|1>" : "|0>"));
        }
    }
}

public class QuantumSimulator {
    public static void main(String[] args) {
        QuantumCircuit circuit = new QuantumCircuit(3);

        QuantumGate xGate = new XGate();

        circuit.applyGate(0, xGate);
        circuit.applyGate(2, xGate);

        circuit.visualize();
    }
}