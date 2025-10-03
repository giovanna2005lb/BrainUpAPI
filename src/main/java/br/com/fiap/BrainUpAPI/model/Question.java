package br.com.fiap.BrainUpAPI.model;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;


@Data
@Getter
@Setter
public class Question {
    private UUID id = UUID.randomUUID();

    private String text;

    private List<Alternative> alternatives;
}
