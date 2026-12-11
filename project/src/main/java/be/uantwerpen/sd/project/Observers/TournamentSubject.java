package be.uantwerpen.sd.project.Observers;

public interface TournamentSubject {
    public String addObserver(TournamentObserver o);
    public String removeObserver(TournamentObserver o);
    public void notifyObservers();
}
