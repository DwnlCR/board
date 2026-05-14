package br.com.dwnl.service;

import br.com.dwnl.dto.CardDetailsDTO;
import br.com.dwnl.persistence.dao.CardDAO;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class CardQueryService {
    private Connection connection;

    public Optional<CardDetailsDTO> findById(final long id) throws SQLException{
        var dao = new CardDAO(connection);
        return dao.findById(id);
    }
}
