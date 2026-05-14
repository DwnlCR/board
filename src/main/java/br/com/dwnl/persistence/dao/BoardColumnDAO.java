package br.com.dwnl.persistence.dao;

import br.com.dwnl.dto.BoardColumnDTO;
import br.com.dwnl.persistence.entity.BoardColumnEntity;
import br.com.dwnl.persistence.entity.CardEntity;
import com.mysql.cj.jdbc.StatementImpl;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static br.com.dwnl.persistence.entity.BoardColumnKindEnum.findByName;
import static java.util.Objects.isNull;

@AllArgsConstructor
public class BoardColumnDAO {

    private final Connection connection;

    public BoardColumnEntity insert(final BoardColumnEntity boardColumnEntity) throws SQLException{
        var sql = "INSERT INTO BOARDS_COLUMNS (name, `order`, kind, board_id) VALUES (?, ?, ?, ?)";
        try(var statement = connection.prepareStatement(sql)){
            var i = 1;
            statement.setString(i++, boardColumnEntity.getName());
            statement.setInt(i++, boardColumnEntity.getOrder());
            statement.setString(i++, boardColumnEntity.getKind().name());
            statement.setLong(i, boardColumnEntity.getBoard().getId());
            statement.executeUpdate();
            if (statement instanceof StatementImpl impl){
                boardColumnEntity.setId(impl.getLastInsertID());
            }
            return boardColumnEntity;
        }
    }

    public List<BoardColumnEntity> findByBoardId(final long boardId) throws SQLException{
        List<BoardColumnEntity> entities = new ArrayList<>();
        var sql = "SELECT id, name, `order`, kind FROM BOARDS_COLUMNS WHERE board_id = ? ORDER BY `order`";
        try(var statement = connection.prepareStatement(sql)){
            statement.setLong(1, boardId);
            statement.executeQuery();
            var resultSet = statement.getResultSet();
            while (resultSet.next()){
                var entity = new BoardColumnEntity();
                entity.setId(resultSet.getLong("id"));
                entity.setName(resultSet.getString("name"));
                entity.setOrder(resultSet.getInt("order"));
                entity.setKind(findByName(resultSet.getString("kind")));
                entities.add(entity);
            }
            return entities;
        }
    }

    public List<BoardColumnDTO> findByBoardIdWithDetails(final long boardId) throws SQLException{
        List<BoardColumnDTO> dtos = new ArrayList<>();
        var sql = "SELECT bc.id, bc.name, bc.kind, " +
                "(SELECT COUNT(c.id) FROM CARDS c WHERE board_column_id = bc.id) cards_amount" +
                " FROM BOARDS_COLUMNS bc WHERE board_id = ? ORDER BY bc.`order`;";
        try(var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, boardId);
            statement.executeQuery();
            var resultSet = statement.getResultSet();
            while (resultSet.next()) {
                var dto = new BoardColumnDTO(resultSet.getLong("id"),
                        resultSet.getString("name"),
                        resultSet.getString("kind"),
                        resultSet.getInt("cards_amount")
                );
                dtos.add(dto);
            }
            return dtos;
        }
    }

    public Optional<BoardColumnEntity> findById(final long boardId) throws SQLException{
        var sql = "SELECT bc.name, bc.kind, c.id, c.title, c.description FROM BOARDS_COLUMNS bc" +
                " LEFT JOIN CARDS c ON c.board_column_id = bc.id " +
                "WHERE bc.id = ?;";
        try(var statement = connection.prepareStatement(sql)){
            statement.setLong(1, boardId);
            statement.executeQuery();
            var resultSet = statement.getResultSet();
            if(resultSet.next()){
                var entity = new BoardColumnEntity();
                entity.setName(resultSet.getString("name"));
                entity.setKind(findByName(resultSet.getString("kind")));
                do {
                    if(isNull(resultSet.getString("title"))){
                        break;
                    }
                    var card = new CardEntity();
                    card.setId(resultSet.getLong("id"));
                    card.setTitle(resultSet.getString("title"));
                    card.setDescription(resultSet.getString("description"));
                    entity.getCards().add(card);
                }while (resultSet.next());
                return Optional.of(entity);
            }
            return Optional.empty();
        }
    }
}
