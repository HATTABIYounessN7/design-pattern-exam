package hattabi.youness;

import hattabi.youness.activation.SoftMax;
import hattabi.youness.activation.legacy.LegacyActivationAdapter;
import hattabi.youness.activation.legacy.LegacyTanh;
import hattabi.youness.core.HiddenLayer;
import hattabi.youness.core.InputLayer;
import hattabi.youness.core.NeuralNetwork;
import hattabi.youness.core.OutputLayer;
import hattabi.youness.observer.Dashboard;
import hattabi.youness.security.Role;
import hattabi.youness.security.SecurityContext;

public class Main {
    public static void main(String[] args) {
        SecurityContext.INSTANCE.login("Youness", Role.ADMIN);

        NeuralNetwork nn = new NeuralNetwork();
        nn.addLayer(new InputLayer(3));
        nn.addLayer(new HiddenLayer(5, new LegacyActivationAdapter(new LegacyTanh()))); // Adapter
        nn.addLayer(new OutputLayer(2, new SoftMax())); // Strategy
        nn.connectLayers();

        Dashboard dash = new Dashboard();
        nn.addObserver(dash); // Observer

        try {
            nn.predict(new double[] { 1, 0, 1 });
        } // State: refused
        catch (IllegalStateException e) {
            System.out.println("Expected: " + e.getMessage());
        }

        nn.train(); // CONSTRUCTION -> TRAINING -> TRAINED
        double[] y = nn.predict(new double[] { 1, 0, 1 });
        System.out.println("y0=" + y[0] + " y1=" + y[1] + " sum=" + (y[0] + y[1]));
        dash.printStats();
    }
}