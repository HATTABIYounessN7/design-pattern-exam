package hattabi.youness.state;

import hattabi.youness.core.NeuralNetwork;

public class ConstructionState implements NetworkState {
    @Override
    public String name() {
        return "CONSTRUCTION";
    }

    @Override
    public void train(NeuralNetwork n) {
        n.setState(new TrainingState());
        n.runTraining();
        n.setState(new TrainedState());
    }

    @Override
    public void fit(NeuralNetwork n) {
        n.setState(new TrainedState());
    }
}
