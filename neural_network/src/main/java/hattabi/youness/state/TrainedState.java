package hattabi.youness.state;

import hattabi.youness.core.NeuralNetwork;

public class TrainedState implements NetworkState {
    @Override
    public String name() {
        return "TRAINED";
    }

    @Override
    public double[] predict(NeuralNetwork n, double[] in) {
        return n.forward(in);
    }
}
