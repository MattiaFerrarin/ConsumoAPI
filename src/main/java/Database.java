import javax.swing.plaf.nimbus.State;
import javax.xml.transform.Result;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static java.lang.IO.println;

public class Database {
    private static Database instance = null;
    private Connection connection;

    private Database(){
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:pokemon.db");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static Database getInstance(){
        if(instance != null){
            return instance;
        }else {
            instance = new Database();
            return instance;
        }
    }

    public Pokemon getPokemonByName(String name) {
        String query = """
                SELECT p.id AS id, p.name AS name, t1.name AS t1, t2.name AS t2
                FROM Pokemon p
                INNER JOIN Types ts ON p.types_id = ts.id
                LEFT JOIN Type t1 ON ts.type1 = t1.name
                LEFT JOIN Type t2 ON ts.type2 = t2.name
                WHERE p.name = ?
                """;
        try(PreparedStatement smt = connection.prepareStatement(query)){
            smt.setString(1, name);

            try (ResultSet result = smt.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                int rid = result.getInt("id");
                String rname = result.getString("name");
                String rt1 = result.getString("t1");
                String rt2 = result.getString("t2");

                if (rname == null) {
                    return null;
                }

                List<Types> types = new ArrayList<>();
                if (rt1 != null) {
                    types.add(new Types(new Type(rt1)));
                }
                if (rt2 != null) {
                    types.add(new Types(new Type(rt2)));
                }
                return new Pokemon(rid, rname, types);
            }
        } catch (SQLException e) {
            println("Error while retrieving data from database: " + e.getMessage());
            return null;
        }
    }

    public void savePokemon(Pokemon pk){
        List<Types> pkTypes = pk.types();

        String type1 = pkTypes.get(0).type().name();
        String type2 = pkTypes.size() > 1 ? pkTypes.get(1).type().name() : null;

        String query = "INSERT OR REPLACE INTO Pokemon (id, name, types_id) VALUES (?, ?, ?)";

        try {
            int typesId = getOrCreateTypesId(type1, type2);

            try (PreparedStatement smt = connection.prepareStatement(query)) {
                smt.setInt(1, pk.id());
                smt.setString(2, pk.name());
                smt.setInt(3, typesId);
                smt.executeUpdate();
            }
        } catch (SQLException e) {
            println("Error while saving data to database: " + e.getMessage());
        }
    }

    private void ensureTypeExists(String typeName) throws SQLException {
        if (typeName == null || typeName.isBlank()) {
            return;
        }
        String sql = "INSERT OR IGNORE INTO Type (name) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, typeName);
            ps.executeUpdate();
        }
    }

    private int getOrCreateTypesId(String type1, String type2) throws SQLException {
        ensureTypeExists(type1);
        ensureTypeExists(type2);

        String selectSql = (type2 == null)
                ? "SELECT id FROM Types WHERE type1 = ? AND type2 IS NULL"
                : "SELECT id FROM Types WHERE type1 = ? AND type2 = ?";

        try (PreparedStatement ps = connection.prepareStatement(selectSql)) {
            ps.setString(1, type1);
            if (type2 != null) {
                ps.setString(2, type2);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        String insertSql = "INSERT INTO Types (type1, type2) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, type1);
            if (type2 == null) {
                ps.setNull(2, java.sql.Types.VARCHAR);
            } else {
                ps.setString(2, type2);
            }
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve or create Types row for " + type1 + "/" + type2);
    }
}
