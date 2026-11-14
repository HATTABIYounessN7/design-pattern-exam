package hattabi.youness.core;

import java.util.ArrayList;
import java.util.List;

import hattabi.youness.activation.ActivationFunction;

public class Layer {
    protected final List<Neuron> neurons = new ArrayList<>();

    public Layer(int size, ActivationFunction activation) {
        for (int i = 0; i < size; i++) {
            neurons.add(new Neuron(activation));
        }
    }

    public List<Neuron> getNeurons() {
        return neurons;
    }

    public void propagate() {
        double[] sums = neurons.stream().mapToDouble(Neuron::weightedSum).toArray();
        double[] out = neurons.get(0).getActivation().activate(sums);
        for (int i = 0; i < neurons.size(); i++) {
            neurons.get(i).setOutput(out[i]);
        }
    }

    public double[] getOutputs() {
        return neurons.stream().mapToDouble(Neuron::getOutput).toArray();
    }
}
