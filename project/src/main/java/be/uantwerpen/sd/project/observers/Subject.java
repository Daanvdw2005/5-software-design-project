package be.uantwerpen.sd.project.observers;

public interface Subject {
    public String addObserver(Observer o);
    public String removeObserver(Observer o);
    public void notifyObservers();
}
