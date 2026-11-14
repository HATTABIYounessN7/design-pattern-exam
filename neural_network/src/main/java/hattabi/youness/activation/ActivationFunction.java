package hattabi.youness.activation;

import java.util.Arrays;

public interface ActivationFunction {
    public double activate(double x);

    default double[] activate(double[] xs) {
        return Arrays.stream(xs).map(this::activate).toArray();
    }

    public String name();
}
