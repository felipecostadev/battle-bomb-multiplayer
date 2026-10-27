package edu.ucsal.bbm;

public enum BattleBombGameState {

    WAITING("Aguardando..."),

    MIDDLE_GAME("Andamento - "),

    END_GAME("Fim de Jogo!");

    private final String name;

    BattleBombGameState(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}