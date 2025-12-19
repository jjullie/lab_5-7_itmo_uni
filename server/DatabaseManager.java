package server;

import java.sql.*;
import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.concurrent.Executors;
import java.util.logging.Logger;
import MyClass.*;

public class DatabaseManager {
    private static final Logger logger = Logger.getLogger(DatabaseManager.class.getName());
    public static Connection conn;

    public DatabaseManager(String url, String user, String password) throws SQLException {
        this.conn = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/collection_db",
                "s467023",
                "QCNh)8592"
        );
        this.conn.setNetworkTimeout(Executors.newFixedThreadPool(1), 5000);
        createTablesIfNotExist();
    }

    public void createTablesIfNotExist() throws  SQLException {
        try( Statement statement = conn.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users ( " +
                    "id SERIAL PRIMARY KEY, " +
                    "username VARCHAR (50) UNIQUE NOT NULL, " +
                    "password_hash VARCHAR(128) NOT NULL, " +
                    "salt VARCHAR(64) NOT NULL )"
            );

            statement.executeUpdate("CREATE TABLE IF NOT EXISTS objects (" +
                    "id INTEGER PRIMARY KEY DEFAULT nextval('object_id_seq'), " +
                    "owner_id INTEGER REFERENCES users(id), " +
                    "username VARCHAR(200) NOT NULL, " +
                    "creation_date TIMESTAMP NOT NULL, " +
                    "name VARCHAR(200) NOT NULL, " +
                    "coordinates_x DOUBLE PRECISION NOT NULL, " +
                    "coordinates_y REAL NOT NULL, " +
                    "area FLOAT NOT NULL, " +
                    "number_of_rooms INTEGER NOT NULL, " +
                    "furnish VARCHAR(20) NOT NULL, " +
                    "view VARCHAR(20) NOT NULL, " +
                    "transport VARCHAR(20) NOT NULL, " +
                    "house_year INTEGER NOT NULL, " +
                    "house_number_of_floors BIGINT NOT NULL, " +
                    "house_number_of_flats_on_floor INTEGER NOT NULL, " +
                    "house_number_of_lifts BIGINT NOT NULL, " +
                    "house_name VARCHAR(200) NOT NULL)");

            statement.executeUpdate("CREATE SEQUENCE IF NOT EXISTS object_id_seq");
        }
    }

    /** PILOT VERSION
    public void createTable(Connection conn, String table_name) {
        Statement statement;
        try {
            String query = "create table " + table_name + "";
            statement = conn.createStatement();
            statement.executeUpdate(query);
            System.out.println("Таблица создана");
        } catch (Exception e) {
            System.out.println("Ошибка " + e.getMessage());
        }
    }
     **/

    public User authenticate(String username, String passwordHash) throws SQLException {
        String query = "SELECT id, password_hash, salt FROM users WHERE username = ?";
        try(PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, username);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (passwordHash.equals(storedHash)) {
                    return new User(
                            rs.getInt("id"),
                            storedHash,
                            username,
                            rs.getString("salt")
                    );
                }
            }
            return null;
        }
    }

    public String getUserSalt(String username) throws SQLException {
        String query = "SELECT salt FROM users WHERE username = ?";
        try(PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setString(1, username);
            ResultSet rs = statement.executeQuery();
            return rs.next() ? rs.getString("salt") : null;
        }
    }

    public boolean registerUser(String username, String passwordHash, String salt) throws SQLException {
        String query = "INSERT INTO users (username, password_hash, salt) VALUES (?, ?, ?)";
        try(PreparedStatement statement = conn.prepareStatement(query)){
            statement.setString(1, username);
            statement.setString(2, passwordHash); // Используем готовый хеш
            statement.setString(3, salt);

            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            if(e.getSQLState().equals("23505")){
                throw new SQLException("Пользователь с таким именем уже существует");
            }
            throw e;
        }
    }


    public static LinkedHashSet<MyClass> loadCollection() throws SQLException {
        LinkedHashSet<MyClass> collection = new LinkedHashSet<>();
        String sql = "SELECT * FROM objects";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                MyClass obj = new MyClass();
                obj.setId(rs.getInt("id"));
                obj.setName(rs.getString("name"));

                Coordinates coordinates = new Coordinates();
                coordinates.SetX(rs.getDouble("coordinates_x"));
                coordinates.SetY(rs.getFloat("coordinates_y"));
                obj.SetCoordinates(coordinates);

                obj.SetArea(rs.getFloat("area"));
                obj.SetnumberOfRooms(rs.getInt("number_of_rooms"));
                obj.Furnish(MyClass.Furnish.valueOf(rs.getString("furnish")));
                obj.setView(MyClass.View.valueOf(rs.getString("view")));
                obj.setTransport(MyClass.Transport.valueOf(rs.getString("transport")));

                House house = new House();
                // Здесь house_name уже сохранен в БД, просто загружаем его
                house.setName(rs.getString("house_name"));
                house.SetYear(rs.getInt("house_year"));
                house.SetNumberOfFloors(rs.getLong("house_number_of_floors"));
                house.SetNumberOfFlatsOnFloor(rs.getInt("house_number_of_flats_on_floor"));
                house.SetNumberOfLifts(rs.getLong("house_number_of_lifts"));
                obj.setHouse(house);

                obj.SetCreationDate(rs.getTimestamp("creation_date").toInstant().atZone(ZoneId.systemDefault()));

                obj.setusername(rs.getString("username"));

                collection.add(obj);
            }
        }
        return collection;
    }

    public boolean addObject(MyClass obj, int owner_id, String username) throws SQLException {
        String query = "INSERT INTO objects (" +
                "owner_id, username, creation_date, name, coordinates_x, coordinates_y, area, " +
                "number_of_rooms, furnish, view, transport, house_year, " +
                "house_number_of_floors, house_number_of_flats_on_floor, house_number_of_lifts, house_name) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try(PreparedStatement statement = conn.prepareStatement(query)){
            statement.setInt(1, owner_id);
            statement.setString(2, username);
            statement.setTimestamp(3, Timestamp.from(obj.getCreationDate().toInstant()));
            statement.setString(4, obj.getName());
            statement.setDouble(5, obj.getCoordinates().getX());
            statement.setFloat(6, obj.getCoordinates().getY());
            statement.setFloat(7, obj.getArea());
            statement.setInt(8, obj.getNumberOfRooms());
            statement.setString(9, obj.getFurnish().name());
            statement.setString(10, obj.getView().name());
            statement.setString(11, obj.getTransport().name());
            statement.setInt(12, obj.getHouse().getYear());
            statement.setLong(13, obj.getHouse().getNumberOfFloors());
            statement.setInt(14, obj.getHouse().getNumberOfFlatsOnFloor());
            statement.setLong(15, obj.getHouse().getNumberOfLifts());


            String houseName = generateHouseName(obj, owner_id, username);
            statement.setString(16, houseName);

            ResultSet rs = statement.executeQuery();

            while(rs.next()){
                obj.setId(rs.getInt("id"));
                return true;
            }
            return false;
        }
    }

    private String generateHouseName(MyClass obj, int owner_id, String username) {

        if (obj == null || obj.getHouse() == null) {
            return "Без названия";
        }
        return String.format("Дом '%s' | Вл:%d | X:%.2f Y:%.2f | Пл:%.1f | Ком:%d | %s | %s | %s | Год:%d | Этаж:%d | Кв/эт:%d | Лифт:%d",
                obj.getName(),
                owner_id,
                ///username,
                obj.getCoordinates().getX(),
                obj.getCoordinates().getY(),
                obj.getArea(),
                obj.getNumberOfRooms(),
                obj.getFurnish().name(),
                obj.getView().name(),
                obj.getTransport().name(),
                obj.getHouse().getYear(),
                obj.getHouse().getNumberOfFloors(),
                obj.getHouse().getNumberOfFlatsOnFloor(),
                obj.getHouse().getNumberOfLifts());
    }

    public boolean updateObj(MyClass obj, int owner_id, String username) throws SQLException {
        String query = "UPDATE objects SET " +
                "name = ?, " +
                "coordinates_x = ?, " +
                "coordinates_y = ?, " +
                "area = ?, " +
                "number_of_rooms = ?, " +
                "furnish = ?, " +
                "view = ?, " +
                "transport = ?, " +
                "house_year = ?, " +
                "house_number_of_floors = ?, " +
                "house_number_of_flats_on_floor = ?, " +
                "house_number_of_lifts = ?, " +
                "house_name = ? " +
                "WHERE id = ? AND owner_id = ?";

        try (PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, obj.getName());
            statement.setDouble(2, obj.getCoordinates().getX());
            statement.setFloat(3, obj.getCoordinates().getY());
            statement.setFloat(4, obj.getArea());
            statement.setInt(5, obj.getNumberOfRooms());
            statement.setString(6, obj.getFurnish().name());
            statement.setString(7, obj.getView().name());
            statement.setString(8, obj.getTransport().name());

            statement.setInt(9, obj.getHouse().getYear());
            statement.setLong(10, obj.getHouse().getNumberOfFloors());
            statement.setInt(11, obj.getHouse().getNumberOfFlatsOnFloor());
            statement.setLong(12, obj.getHouse().getNumberOfLifts());

            statement.setString(13, username);
            statement.setInt(14, obj.getId());
            statement.setInt(15, owner_id);

            String houseName = generateHouseName(obj, owner_id, username);
            statement.setString(16, houseName);

            return statement.executeUpdate() > 0;
        }
    }


    public boolean removeObj(int id, int owner_id, String username) throws SQLException{
        String query = "DELETE FROM objects WHERE id = ? AND owner_id = ?";
        try(PreparedStatement statement = conn.prepareStatement(query)){
            statement.setInt(1, id);
            statement.setInt(2,owner_id);
            return statement.executeUpdate() > 0;
        }
    }


    public void clearCollection(int owner_id, String username) throws SQLException {
        String query = "DELETE FROM objects WHERE owner_id = ?";
        try (PreparedStatement statement = conn.prepareStatement(query)) {
            statement.setInt(1, owner_id);
            statement.executeUpdate();
            System.out.println("Collection deleted");
        }
    }
}
