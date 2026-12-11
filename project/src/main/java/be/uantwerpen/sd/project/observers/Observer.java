package be.uantwerpen.sd.project.observers;

import be.uantwerpen.sd.project.Player;

import java.util.List;

public interface Observer {
    public void update(Player winner, List<Player> losers, boolean draw);
}
