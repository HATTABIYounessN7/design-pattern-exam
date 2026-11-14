package hattabi.youness.core;

import hattabi.youness.activation.Identity;

public class InputLayer extends Layer {
    public InputLayer(int size) {
        super(size, new Identity());
    }

    public void setInputs(double[] in) {
        if (in.length != neurons.size())
            throw new IllegalArgumentException("Expected " + neurons.size() + " inputs");
        for (int i = 0; i < in.length; i++)
            neurons.get(i).setOutput(in[i]);
    }

    @Override
    public void propagate() {
        /* nothing to compute */ }
}
