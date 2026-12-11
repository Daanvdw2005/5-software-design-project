package be.uantwerpen.sd.project.Observers;

public interface Subject {
    public String addObserver(Observer o);
    public String removeObserver(Observer o);
    public void notifyObservers();
}
