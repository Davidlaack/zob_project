package zob.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

import zob.datahandler.Station;
import zob.datahandler.ZOB;

public class ZobController {

    public static void zobCreate(ZOB zob) {
        Connection conn = DBConnector.connect();

        try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO zob(name) VALUES(?)")) {
            ps.setString(1, zob.id);
            ps.execute();
        } catch (SQLException e) {
            System.err.println("Zob-Station Database error" + e.getMessage());
        }

        try (PreparedStatement ps = conn.prepareStatement("INSERT OR IGNORE INTO station(name, is_zob) VALUES (?,(SELECT id from zob WHERE name = ?))")) {
            ps.setString(1, zob.id);
            ps.setString(2, zob.id);
            ps.execute();
        } catch (SQLException e) {
            System.err.println("Zob-Station Database error" + e.getMessage());
        }

        for (Station station : zob.stations) {
            StationController.stationCreate(station);

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO zob_station(zob_id, station_id) VALUES ((SELECT id from zob WHERE name = ?), (SELECT id from station where name = ? ))")) {

                ps.setString(1, zob.id);
                ps.setString(2, station.id);
                ps.execute();

            } catch (SQLException e) {
                System.err.println("Zob database error: " + e.getMessage());
            }
        }
    }
    
    
    
    public static List<Station> getAllZobStations(String name) {
    	Connection conn = DBConnector.connect();
    	
    	List<Station> stations= new LinkedList<>();
    	
    	try(PreparedStatement ps = conn.prepareStatement("SELECT station.* FROM zob_station, station WHERE zob_station.station_id = station_id AND zob_station.zob:id = (SELECT id from zob WHERE name = ?)"))

    	{
    		ps.setString(1, name);
    		
    		ResultSet rs = ps.executeQuery();
    		while(rs.next()) {
    			stations.add( new Station(rs.getString(name)));
    			
    		}
    	}
    	catch(SQLException e) {
    		System.err.println("Stations Database error: " + e.getMessage());
    	}
    	
    	return stations;
    }
    
    
    public static List<ZOB> getAllZobs() {
    	List<ZOB> zobs = new LinkedList<>();
    	List<String> zob_names = new LinkedList<>();
    	
    	Connection conn = DBConnector.connect();
    	
    	try(PreparedStatement ps = conn.prepareStatement("SELECT * from zob")) {
    		ResultSet rs = ps.executeQuery();
    		while(rs.next()) {
    			zob_names.add(rs.getString("name"));
    		}
    		rs.close();
    		ps.close();
    		}
    	catch(SQLException e ) {
    		System.err.println("Station database error " + e.getMessage());
    	}
    	
    	for (String name : zob_names) {
    		ZOB zob = ZobController.getZob(name);
    		zobs.add(zob);
    	}
    	
    	return zobs;
    }
    
    
    public static ZOB getZob(String name) {
    	ZOB zob = null;
    	Connection conn = DBConnector.connect();
    	
    	try(PreparedStatement ps = conn.prepareStatement("SELECT * from zob WHERE name = ?")) {
    		ps.setString(1,  name);
    		
    		ResultSet rs = ps.executeQuery();
    		if(rs.next()) {
    			zob = new ZOB(rs.getString("name"));
    		}
    	}
    	catch(SQLException e) {
    		System.err.println("Station database error: " + e.getMessage());
    	}
    	
    	
    	List<Station> stations = ZobController.getAllZobStations(name);
    	zob.stations.addAll(stations);
    	
    	return zob;
    }

    
}