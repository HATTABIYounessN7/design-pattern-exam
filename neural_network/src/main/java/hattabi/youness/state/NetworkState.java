package hattabi.youness.state;

import hattabi.youness.core.NeuralNetwork;

public interface NetworkState {
    default void train(NeuralNetwork n) {
        throw new IllegalStateException("train() not allowed in state " + name());
    }

    default void fit(NeuralNetwork n) {
        throw new IllegalStateException("fit() not allowed in state " + name());
    }

    default double[] predict(NeuralNetwork n, double[] in) {
        throw new IllegalStateException("predict() not allowed in state " + name());
    }

    String name();
}
