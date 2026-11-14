package hattabi.youness.observer;

public interface NetworkObserver {
    void onStateChanged(String oldState, String newState);
}
