package br.com.dwnl.service;

import br.com.dwnl.dto.BoardColumnDTO;
import br.com.dwnl.dto.BoardDetailsDTO;
import br.com.dwnl.persistence.dao.BoardColumnDAO;
import br.com.dwnl.persistence.dao.BoardDAO;
import br.com.dwnl.persistence.entity.BoardColumnEntity;
import br.com.dwnl.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static br.com.dwnl.persistence.entity.BoardColumnKindEnum.findByName;

@AllArgsConstructor
public class BoardQueryService {

    private Connection connection;

    public Optional<BoardEntity> findById(final long id) throws SQLException {
        var boardDAO = new BoardDAO(connection);
        var boardColumnDAO = new BoardColumnDAO(connection);
        var optional = boardDAO.findById(id);
        if (optional.isPresent()){
            var entity = optional.get();
            entity.setBoardColumn(boardColumnDAO.findByBoardId(entity.getId()));
            return Optional.of(entity);
        }
        return Optional.empty();
    }

    public Optional<BoardDetailsDTO> showBoardDetails(final long id) throws SQLException{
        var dao = new BoardDAO(connection);
        var boardColumnDAO = new BoardColumnDAO(connection);
        var optional = dao.findById(id);
        if(optional.isPresent()){
            var entity = optional.get();
            var columns = boardColumnDAO.findByBoardIdWithDetails(entity.getId());
            var dto = new BoardDetailsDTO(entity.getId(), entity.getName(), columns);
            return Optional.of(dto);
        }
        return Optional.empty();
    }
}
