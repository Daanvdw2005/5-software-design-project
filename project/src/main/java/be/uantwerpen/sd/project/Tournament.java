package be.uantwerpen.sd.project;

import java.time.LocalDate;
import java.util.List;

public class Tournament {
    private int id;
    private String name;
    private GameType gameType;
    private  int numberOfRounds;
    private LocalDate date;
    private String description;
    private List<Player> players;
    private List<Round> rounds; // TODO create rounds variable
    private PairingStrategy pairingStrategy; // TODO create PairingStrategy variable


}
