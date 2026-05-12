package zob.database;

import zob.datahandler.Station;
import zob.model.Route;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

public class RouteController {

    public static void routeCreate(Route route) {
        Connection conn = DBConnector.connect();

        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO route(name) VALUES (?)")) {
            ps.setString(1, route.id);
            ps.execute();
        } catch (SQLException e) {
            System.err.println("Route Database Error: " + e.getMessage());
        }

        for (int i = 0; i < route.stations.size(); i++) {
            Station station = route.stations.get(i);

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO route_station( route_id, station_id, station_number ) " +
                    "VALUES ((SELECT id from route WHERE name = ?), " +
                    "(SELECT id from station where name = ?), ?)")) {

                ps.setString(1, route.id);
                ps.setString(2, station.id);
                ps.setInt(3, i);

                ps.execute();
            } catch (SQLException e) {
                System.err.println("Route Database Error: " + e.getMessage());
            }
        }
    }

    public static Route getRoute(String name) {
        Connection conn = DBConnector.connect();
        Route route = null;

        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM route WHERE name = ?")) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();

            if (rs.first()) {
                route = new Route(name);
            }
        } catch (SQLException e) {
            System.err.println("Route Database Error: " + e.getMessage());
        }

        return route;
    }

    public static List<Station> getAllStationsInRoute(int route_id) {
        List<Station> stations = new LinkedList<>();
        Connection conn = DBConnector.connect();

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT station.* FROM station, route_station WHERE route_station.station_id = station.id AND route_station.route_id = ?")) {
            ps.setInt(1, route_id);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                stations.add(new Station(rs.getString("name")));
            }
        } catch (SQLException e) {
            System.err.println("getAllStationsInRoute Database Error: " + e.getMessage());
        }

        return stations;
    }

    public static List<Route> getAllRoutes() {
        List<Route> routes = new LinkedList<>();
        Connection conn = DBConnector.connect();

        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM route")) {
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Route route = new Route(rs.getString("name"));
                route.stations.addAll(getAllStationsInRoute(rs.getInt("id")));
                routes.add(route);
            }
        } catch (SQLException e) {
            System.err.println("getAllRoutes Database Error: " + e.getMessage());
        }

        return routes;
    }
}