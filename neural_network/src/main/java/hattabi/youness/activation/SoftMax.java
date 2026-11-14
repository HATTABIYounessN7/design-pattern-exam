package hattabi.youness.activation;

import java.util.Arrays;

public class SoftMax implements ActivationFunction {

    @Override
    public String name() {
        return "SoftMax";
    }

    @Override
    public double activate(double x) {
        throw new UnsupportedOperationException("SoftMax needs a whole vector");
    }

    @Override
    public double[] activate(double[] xs) {
        double max = Arrays.stream(xs).max().orElse(0);
        double[] e = Arrays.stream(xs).map(v -> Math.exp(v - max)).toArray();
        double sum = Arrays.stream(e).sum();
        return Arrays.stream(e).map(v -> v / sum).toArray();
    }
}
