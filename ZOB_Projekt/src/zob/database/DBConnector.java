package zob.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnector {
    private static Connection conn;
    private static String database_string = "jdbc:sqlite:zob_database.db";

    private DBConnector() {
    }

    public static Connection connect() {
        try {
            if (DBConnector.conn == null) {
                DBConnector.conn = DriverManager.getConnection(database_string);
                DBConnector.setupDatabase();
            }
        } catch (SQLException e) {
            System.err.println("Database connection error: " + e.getMessage());
        }
        return DBConnector.conn;
    }

    public static void setupDatabase() {
        Connection conn = connect();

        try (Statement stmt = conn.createStatement()) {

            // 1. ZOB
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS zob (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    location TEXT
                );
            """);

            // 2. Station
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS station (
                    id INTEGER PRIMARY KEY,
                    station_name TEXT NOT NULL,
                    isZobStation INTEGER DEFAULT 0
                );
            """);

            // 3. Route
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS route (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    schedule_info TEXT
                );
            """);

            // 4. Person
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS person (
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL
                );
            """);

            // 5. Bus
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS bus (
                    id INTEGER PRIMARY KEY,
                    max_passenger INTEGER NOT NULL,
                    route_id INTEGER,
                    current_station_id INTEGER,
                    default_station_id INTEGER,
                    FOREIGN KEY (route_id) REFERENCES route(id),
                    FOREIGN KEY (current_station_id) REFERENCES station(id),
                    FOREIGN KEY (default_station_id) REFERENCES station(id)
                );
            """);

            // 6. Route_Station (Junction-Tabelle)
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS route_station (
                    id INTEGER PRIMARY KEY,
                    route_id INTEGER NOT NULL,
                    station_id INTEGER NOT NULL,
                    stop_order INTEGER NOT NULL,
                    FOREIGN KEY (route_id) REFERENCES route(id),
                    FOREIGN KEY (station_id) REFERENCES station(id)
                );
            """);

            // 7. Passenger
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS passenger (
                    id INTEGER PRIMARY KEY,
                    person_id INTEGER NOT NULL,
                    bus_id INTEGER NOT NULL,
                    start_station_id INTEGER NOT NULL,
                    destination_station_id INTEGER NOT NULL,
                    ticket_number TEXT,
                    boarding_time TEXT,
                    FOREIGN KEY (person_id) REFERENCES person(id),
                    FOREIGN KEY (bus_id) REFERENCES bus(id),
                    FOREIGN KEY (start_station_id) REFERENCES station(id),
                    FOREIGN KEY (destination_station_id) REFERENCES station(id)
                );
            """);

        } catch (SQLException e) {
            System.err.println("Query Error: " + e.getMessage());
        }
    }
}