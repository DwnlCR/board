package br.com.dwnl;

import br.com.dwnl.persistence.migration.MigrationStrategy;
import br.com.dwnl.ui.MainMenu;

import java.sql.SQLException;

import static br.com.dwnl.persistence.config.ConnectionConfig.getConnection;

public class Main {
    public static void main(String[] args) throws SQLException {
        try(var connection = getConnection()){
            new MigrationStrategy(connection).executeMigration();
        }
        new MainMenu().execute();
    }
}