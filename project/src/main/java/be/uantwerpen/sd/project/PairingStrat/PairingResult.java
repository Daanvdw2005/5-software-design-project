package be.uantwerpen.sd.project.PairingStrat;

import be.uantwerpen.sd.project.Player;

import java.util.List;

public record PairingResult(List<List<Player>> groups, boolean hasLeftover) {}
