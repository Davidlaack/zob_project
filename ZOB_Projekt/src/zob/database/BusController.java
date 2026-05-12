package zob.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

import zob.datahandler.Bus;

public class BusController {

    public void busCreate(Bus bus) {
        Connection conn = DBConnector.connect();

        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO bus (name) VALUES (?)")) {

            ps.setString(1, bus.id);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Bus konnte nicht hinzugefügt werden");
            e.printStackTrace();
        }
    }

    public Bus getBus(String name) {
    	Connection conn = DBConnector.connect();
    	Bus bus = null;
    	
    	try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * from bus WHERE name = ?")) {

            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if(rs.first()) {
            	bus = new Bus(name, rs.getInt("max_passengers"));
            }

        } catch (SQLException e) {
            System.err.println("Abfragefehler: Bus konnte anhand Namen nicht gefunden werden");
            e.printStackTrace();
        }
    
    	
        return bus;
    }
    
    public Bus getBus(int id) {
    	
    	//TODO
    	return null;
    }

    public static List<Bus> getAllBusses() {
        List<Bus> busses = new LinkedList<>();
        Connection conn = DBConnector.connect();
        
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * from bus")) {

            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
            	Bus bus = new Bus(rs.getString("name"), rs.getInt("max_passengers"));
            	busses.add(bus);
            }

        } catch (SQLException e) {
            System.err.println("Abfragefehler: Busse konnten nicht aufgelistet werden.");
            e.printStackTrace();
        }
        
        return busses;
    }
}