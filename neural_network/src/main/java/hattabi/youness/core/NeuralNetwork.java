package hattabi.youness.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import hattabi.youness.observer.NetworkObserver;
import hattabi.youness.state.ConstructionState;
import hattabi.youness.state.NetworkState;

public class NeuralNetwork {
    private final List<Layer> layers = new ArrayList<>();
    private final List<NetworkObserver> observers = new ArrayList<>();
    private NetworkState state = new ConstructionState();

    public void addLayer(Layer l) {
        layers.add(l);
    }

    public void connectLayers() {
        Random rand = new Random();

        for (int i = 0; i < layers.size() - 1; i++) {
            for (Neuron n : layers.get(i).getNeurons()) {
                for (Neuron d : layers.get(i + 1).getNeurons()) {
                    Connection connection = new Connection(n, d, rand.nextDouble());
                    n.addOutgoing(connection);
                    d.addIncoming(connection);
                }
            }
        }

        for (int i = 1; i < layers.size(); i++) {
            for (Neuron n : layers.get(i).getNeurons()) {
                n.setBias(rand.nextDouble());
            }
        }
    }

    public void train() {
        state.train(this);
    }

    public void fit() {
        state.fit(this);
    }

    public double[] predict(double[] input) {
        return state.predict(this, input);
    }

    public void setState(NetworkState newState) {
        String old = state.name();
        this.state = newState;
        observers.forEach(o -> o.onStateChanged(old, newState.name()));
    }

    public String getStateName() {
        return state.name();
    }

    public void addObserver(NetworkObserver o) {
        observers.add(o);
    }

    public void removeObserver(NetworkObserver o) {
        observers.remove(o);
    }

    public double[] forward(double[] input) {
        ((InputLayer) layers.get(0)).setInputs(input);
        for (int i = 1; i < layers.size(); i++)
            layers.get(i).propagate();
        return layers.get(layers.size() - 1).getOutputs();
    }

    public void runTraining() {
        Random rnd = new Random();
        for (int i = 1; i < layers.size(); i++) {
            for (Neuron n : layers.get(i).getNeurons()) {
                n.setBias(rnd.nextDouble());
                n.getIncoming().forEach(c -> c.setWeight(rnd.nextDouble()));
            }
        }
    }
}
