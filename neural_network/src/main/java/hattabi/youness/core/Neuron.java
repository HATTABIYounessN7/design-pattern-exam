package hattabi.youness.core;

import java.util.ArrayList;
import java.util.List;

import hattabi.youness.activation.ActivationFunction;

public class Neuron {
    private double output;
    private double bias;
    private final List<Connection> incoming = new ArrayList<>();
    private final List<Connection> outgoing = new ArrayList<>();
    private final ActivationFunction activation;

    public Neuron(ActivationFunction activation) {
        this.activation = activation;
    }

    public double weightedSum() {
        double s = bias;
        for (Connection c : incoming) {
            s += c.getSource().getOutput() * c.getWeight();
        }

        return s;
    }

    public double getBias() {
        return bias;
    }

    public void setBias(double bias) {
        this.bias = bias;
    }

    public double getOutput() {
        return output;
    }

    public List<Connection> getIncoming() {
        return incoming;
    }

    public List<Connection> getOutgoing() {
        return outgoing;
    }

    public ActivationFunction getActivation() {
        return activation;
    }

    public void setOutput(double output) {
        this.output = output;
    }

    public boolean addIncoming(Connection e) {
        return incoming.add(e);
    }

    public boolean addOutgoing(Connection e) {
        return outgoing.add(e);
    }
}
