package edu.ucsal.bbm;

import lombok.Getter;

import java.io.Serializable;

@Getter
public enum BattleBombGameState implements Serializable {

    WAITING("Aguardando..."),

    MIDDLE_GAME("Andamento - "),

    END_GAME("Fim de Jogo!");

    private final String name;

    BattleBombGameState(String name) {
        this.name = name;
    }

}