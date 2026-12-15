package be.uantwerpen.sd.project.Observers;

public interface MatchSubject {
    public String addObserver(MatchObserver o);
    public String removeObserver(MatchObserver o);
    public void notifyObservers();
}