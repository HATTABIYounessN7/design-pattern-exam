package hattabi.youness.activation.legacy;

import hattabi.youness.activation.ActivationFunction;

public class LegacyActivationAdapter implements ActivationFunction {
    private final LegacyActivation legacy;

    public LegacyActivationAdapter(LegacyActivation legacy) {
        this.legacy = legacy;
    }

    @Override
    public String name() {
        return "Legacy: " + legacy.getClass().getSimpleName();
    }

    @Override
    public double activate(double x) {
        return legacy.compute(x);
    }
}
