package br.com.dwnl.dto;

import br.com.dwnl.persistence.entity.BoardColumnKindEnum;

public record BoardColumnInfoDTO(long id, int order, BoardColumnKindEnum kind) {
}
