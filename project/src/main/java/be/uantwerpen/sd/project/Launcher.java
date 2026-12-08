package be.uantwerpen.sd.project;

// Start class for running the app from IntelliJ (green arrow).
// Java refuses to start a main class that extends javafx.application.Application when JavaFX
// is only on the classpath ("JavaFX runtime components are missing").
// This class does not extend Application, so it starts normally and then launches ViewApp.
public class Launcher {
    public static void main(String[] args) {
        ViewApp.main(args);
    }
}
