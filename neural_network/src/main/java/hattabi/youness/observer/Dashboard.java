package hattabi.youness.observer;

import java.util.ArrayList;
import java.util.List;

public class Dashboard implements NetworkObserver {
    private final List<String> history = new ArrayList<>();

    @Override
    public void onStateChanged(String oldState, String newState) {
        history.add(oldState + " -> " + newState);
        System.out.println("[Dashboard] " + oldState + " -> " + newState);
    }

    public void printStats() {
        System.out.println("[Dashboard] transitions=" + history.size() + " " + history);
    }
}