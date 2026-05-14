package br.com.dwnl.ui;

import br.com.dwnl.dto.BoardColumnInfoDTO;
import br.com.dwnl.dto.BoardDetailsDTO;
import br.com.dwnl.persistence.entity.BoardColumnEntity;
import br.com.dwnl.persistence.entity.BoardColumnKindEnum;
import br.com.dwnl.persistence.entity.BoardEntity;
import br.com.dwnl.persistence.entity.CardEntity;
import br.com.dwnl.service.BoardColumnQueryService;
import br.com.dwnl.service.BoardQueryService;
import br.com.dwnl.service.CardQueryService;
import br.com.dwnl.service.CardService;
import lombok.AllArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

import static br.com.dwnl.persistence.config.ConnectionConfig.getConnection;
import static br.com.dwnl.persistence.entity.BoardColumnKindEnum.CANCEL;
import static br.com.dwnl.persistence.entity.BoardColumnKindEnum.INITIAL;

@AllArgsConstructor
public class BoardMenu {

    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    private final BoardEntity entity;

    public void execute() {
        try {
            System.out.printf("Bem vindo ao board %s, selecione a opção desejada", entity.getId());
            var option = -1;
            while (option != 9) {
                System.out.println("\n1 - Criar um card");
                System.out.println("2 - Mover um card");
                System.out.println("3 - Bloquear um card");
                System.out.println("4 - Desbloquear um card");
                System.out.println("5 - Cancelar um card");
                System.out.println("6 - Visualizar board");
                System.out.println("7 - Visualizar coluna com cards");
                System.out.println("8 - Visualizar card");
                System.out.println("9 - Voltar ao menu anterior");
                System.out.println("10 - Sair");
                option = scanner.nextInt();
                if(option > 4 || option < 1){
                    System.out.println("\nOpção inválida, escolha uma das opções apresentadas a baixo");
                    continue;
                }
                switch (option) {
                    case 1 -> createCard();
                    case 2 -> moveCardToNextColumn();
                    case 3 -> blockCard();
                    case 4 -> unblockCard();
                    case 5 -> cancelCard();
                    case 6 -> showBoard();
                    case 7 -> showColumn();
                    case 8 -> showCard();
                    case 9 -> System.out.println("Voltando ao menu anterior...");
                    case 10 -> System.exit(0);
                }
            }
        }catch (SQLException ex){
            ex.printStackTrace();
            System.exit(0);
        }
    }
    private void createCard() throws SQLException{
        var card = new CardEntity();
        System.out.println("Informe o titulo do card: ");
        card.setTitle(scanner.next());
        System.out.println("Informe a descrição do card: ");
        card.setDescription(scanner.next());
        var initialColumn = entity.getBoardColumn()
                .stream().filter(bc -> bc.getKind().equals(INITIAL))
                .findFirst().orElseThrow();
        card.setBoardColumn(initialColumn);
        try(var connection = getConnection()){
            new CardService(connection).insert(card);
        }
    }

    private void moveCardToNextColumn() throws SQLException{
        System.out.println("Informe o id do card que deseja mover para a próxima coluna: ");
        var cardId = scanner.nextLong();
        var boardColumnsInfo = entity.getBoardColumn().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(var connection = getConnection()){
            new CardService(connection).moveToNextColumn(cardId, boardColumnsInfo);
        }catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void blockCard() throws SQLException {
        System.out.println("Informe o id do card a ser bloqueado: ");
        var cardId = scanner.nextLong();
        System.out.println("Informe o motivo do bloqueio do card: ");
        var reason = scanner.next();
        var boardColumnsInfo = entity.getBoardColumn().stream().map(
                        bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try (var connection = getConnection()) {
            new CardService(connection).block(cardId, reason, boardColumnsInfo);
        }catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void unblockCard() throws SQLException{
        System.out.println("Informe o id do card a ser desbloqueado: ");
        var cardId = scanner.nextLong();
        System.out.println("Informe o motivo do desbloqueio do card: ");
        var reason = scanner.next();
        try(var connection = getConnection()){
            new CardService(connection).unblock(cardId, reason);
        }catch (SQLException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void cancelCard() throws SQLException{
        System.out.println("Informe o id do card que deseja mover para a coluna de cancelamento");
        var cardId = scanner.nextLong();
        var currentColumns = entity.getBoardColumn();
        var cancelColumn = currentColumns.stream()
                .filter(bc -> bc.getKind().equals(CANCEL))
                .findFirst().orElseThrow();

        var boardColumnsInfo = entity.getBoardColumn().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind()))
                .toList();
        try(var connection = getConnection()){
            new CardService(connection).cancel(cardId, cancelColumn.getId(), boardColumnsInfo);
        }catch (RuntimeException ex){
            System.out.println(ex.getMessage());
        }
    }

    private void showBoard() throws SQLException {
        try(var connection = getConnection()){
            var optional = new BoardQueryService(connection).showBoardDetails(entity.getId());
            optional.ifPresent(b -> {
                System.out.printf("Board [%s, %s]\n", b.id(), b.name());
                b.columns().forEach(c -> {
                    System.out.printf("Coluna [%s] | Tipo [%s] | Contém [%s] cards \n", c.name(), c.kind(), c.cardsAmount());
                });
            });
        }
    }

    private void showColumn() {
        var columnsIds = entity.getBoardColumn().stream().map(BoardColumnEntity::getId).toList();
        var selectedColumnId = -1L;
        while (!columnsIds.contains(selectedColumnId)){
            System.out.printf("Escolha uma coluna do board %s\n", entity.getName());
            entity.getBoardColumn().forEach(c -> System.out.printf("%s - %s [%s]\n", c.getId(), c.getName(), c.getKind()));
            selectedColumnId = scanner.nextLong();
        }
        try(var connection = getConnection()){
            var column = new BoardColumnQueryService(connection).findById(selectedColumnId);
            column.ifPresent(col -> {
                System.out.printf("Coluna %s tipo %s\n", col.getName(), col.getKind());
                col.getCards().forEach(card -> System.out.printf("Card %s - %s\nDescrição: %s", card.getId(), card.getTitle(), card.getDescription()));
            });
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void showCard() throws SQLException{
        System.out.println("Informe o id do card que deseja visualizar: ");
        var selectedCardId = scanner.nextLong();
        try(var connection = getConnection()){
            new CardQueryService(connection).findById(selectedCardId)
                    .ifPresentOrElse(c ->{
                        System.out.printf("Card %s - %s\n", c.id(), c.title());
                        System.out.printf("Descrição: %s\n", c.description());
                        System.out.println(c.blocked() ? "Está atualmente bloqueado. Motivo: " + c.blockReason() : "Está atualmente desbloqueado");
                        System.out.printf("Já foi bloqueado %s vezes\n", c.blocksAmount());
                        System.out.printf("No momento está na coluna %s - %s \n", c.columnId(), c.columnName());
                    }, () -> System.out.printf("Não existe um card com o id %s\n", selectedCardId));
        }
    }
}
