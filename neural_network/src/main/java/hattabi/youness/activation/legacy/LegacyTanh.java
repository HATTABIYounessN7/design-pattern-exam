package hattabi.youness.activation.legacy;

public class LegacyTanh implements LegacyActivation {

    @Override
    public double compute(double value) {
        return Math.tanh(value);
    }
}
