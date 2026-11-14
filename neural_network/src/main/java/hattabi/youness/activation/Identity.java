package hattabi.youness.activation;

public class Identity implements ActivationFunction {

    @Override
    public String name() {
        return "Identity";
    }

    @Override
    public double activate(double x) {
        return x;
    }
}
