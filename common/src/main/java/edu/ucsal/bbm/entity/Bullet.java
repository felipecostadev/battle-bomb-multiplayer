package edu.ucsal.bbm.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@RequiredArgsConstructor
public final class Bullet implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Setter
    private byte amount;

}