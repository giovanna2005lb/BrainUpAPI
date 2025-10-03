package br.com.fiap.BrainUpAPI.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;


@Data
@Getter
@Setter
public class Player {
    private UUID id = UUID.randomUUID();
    private String name;
    private int score;
    private boolean active;
}
