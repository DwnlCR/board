package br.com.dwnl.service;

import br.com.dwnl.dto.BoardColumnInfoDTO;
import br.com.dwnl.dto.CardDetailsDTO;
import br.com.dwnl.exception.CardBlockedException;
import br.com.dwnl.exception.CardFinishedException;
import br.com.dwnl.exception.EntityNotFoundException;
import br.com.dwnl.persistence.dao.BlockDAO;
import br.com.dwnl.persistence.dao.CardDAO;
import br.com.dwnl.persistence.entity.CardEntity;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static br.com.dwnl.persistence.entity.BoardColumnKindEnum.CANCEL;
import static br.com.dwnl.persistence.entity.BoardColumnKindEnum.FINAL;

@AllArgsConstructor
public class CardService {
    private final Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException{
        try{
            var dao = new CardDAO(connection);
            dao.insert(entity);
            connection.commit();
            return entity;
        }catch (SQLException ex){
            connection.rollback();
            throw ex;
        }
    }

    public void moveToNextColumn(final long cardId, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId))
            );
            if (dto.blocked()){
                var message = "O card %s está bloqueado, é necessário desbloquea-lo para mover".formatted(cardId);
                throw new CardBlockedException(message);
            }

            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id() == dto.columnId())
                    .findFirst().orElseThrow(
                            () -> new IllegalStateException("O card informado pertence a outro board")
                    );

            if(currentColumn.kind().equals(FINAL)){
                throw new CardFinishedException("O card já está na coluna de finalizado");
            }
            var nextColumn = boardColumnsInfo.stream().filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("O card está cancelado"));
            dao.moveToColumn(nextColumn.id(), cardId);
            connection.commit();
        }catch (SQLException ex){
            connection.rollback();
            throw ex;
        }
    }

    public void cancel(final long cardId, final long cancelColumnId, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException{
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);
            var dto = optional.orElseThrow(
                    () -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId))
            );
            if(dto.blocked()){
                var message = "O card %s está bloqueado, é necessário desbloquea-lo para mover".formatted(cardId);
                throw new CardBlockedException(message);
            }

            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id() == dto.columnId())
                    .findFirst().orElseThrow(
                            () -> new IllegalStateException("O card informado pertence a outro board")
                    );
            if(currentColumn.kind().equals(FINAL)){
                throw new CardFinishedException("O card já está na coluna de finalizado");
            }

            boardColumnsInfo.stream().filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("O card está cancelado"));

            dao.moveToColumn(cancelColumnId ,cardId);
            connection.commit();

        }catch (SQLException ex){
            connection.rollback();
            throw ex;
        }
    }

    public void block(final long id, final String reason, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException{
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);
            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(id)));
            if(dto.blocked()){
                throw new CardBlockedException("O card %s já está bloqueado".formatted(id));
            }
            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id() == (dto.columnId()))
                    .findFirst().orElseThrow();
            if(currentColumn.kind().equals(FINAL) || currentColumn.kind().equals(CANCEL)){
                throw new IllegalStateException("O card está em uma coluna do tipo %s e não pode ser bloquado".formatted(currentColumn.kind()));
            }
            var blockDAO = new BlockDAO(connection);
            blockDAO.block(id, reason);
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void unblock(final long id, final String reason) throws SQLException{
        try{
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);
            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(id)));
            if(!dto.blocked()){
                throw new CardBlockedException("O card %s não está bloqueado".formatted(id));
            }
            var blockDAO = new BlockDAO(connection);
            blockDAO.unblock(id, reason);
            connection.commit();
        }catch (SQLException ex){
            connection.rollback();
            throw ex;
        }
    }
}
