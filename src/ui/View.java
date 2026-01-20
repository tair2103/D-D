package ui;

import domain.util.callbacks.InputCallback;
import domain.util.callbacks.MessageCallback;

public abstract class View {
    public abstract void display(String message);
    public abstract String getUserInput();
    public MessageCallback getMessageCallback() { return this::display; }
    public InputCallback getInputCallback() { return this::getUserInput; }
}
