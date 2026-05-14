package br.com.dwnl.service;

import br.com.dwnl.persistence.dao.BoardColumnDAO;
import br.com.dwnl.persistence.dao.BoardDAO;
import br.com.dwnl.persistence.entity.BoardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;

@AllArgsConstructor
public class BoardService {
    private final Connection connection;

    public BoardEntity insert(final BoardEntity boardEntity) throws SQLException{
        var boardDAO = new BoardDAO(connection);
        var boardColumnDAO = new BoardColumnDAO(connection);
        try{
            boardDAO.insert(boardEntity);
            var columns = boardEntity.getBoardColumn().stream().map(c -> {
               c.setBoard(boardEntity);
               return c;
            }).toList();
            for(var column : columns){
                boardColumnDAO.insert(column);
            }
            connection.commit();
        }catch (SQLException ex){
            connection.rollback();
            throw ex;
        }
        return boardEntity;
    }

    public boolean delete(final long id) throws SQLException {
        var boardDAO = new BoardDAO(connection);
        try{
           if (!boardDAO.exists(id)){
               return false;
           }
            boardDAO.delete(id);
            connection.commit();
            return true;
        }catch (SQLException ex){
            connection.rollback();
            throw ex;
        }
    }
}
