package zob.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;

import zob.datahandler.Station;

public class StationController {
	
	public static void stationCreate(Station station) {
		Connection conn = DBConnector.connect();
		
		try (PreparedStatement ps = conn.prepareStatement("INSERT INTO station(name) VALUES (?)")){
			ps.setString(1,  station.id);
			ps.execute();
		}
		catch (SQLException e) {
			System.err.println("Station database error "+ e.getMessage());
		}
	}
	
	public static Station getStation(String name) {
		Station station = null;
		Connection conn = DBConnector.connect();
		
		try (PreparedStatement ps = conn.prepareStatement("SELECT * from station where name = ?")){
			ps.setString(1,  name);
			ResultSet rs = ps.executeQuery();
			if(rs.first()) {
				station = new Station (rs.getString("name"));
			}
		}
		catch (SQLException e) {
			System.err.println("Station database error " + e.getMessage());
		}
		
		return station;
	}
	
	public static List<Station> getAllStations() {
		List <Station> stations = new LinkedList<>();
		Connection conn = DBConnector.connect();
		
		
		try (PreparedStatement ps = conn.prepareStatement("SELECT * from station")){
			ResultSet rs = ps.executeQuery();
			if(rs.next()) {
				Station station = new Station (rs.getString("name"));
				stations.add(station);
			}
		}
		catch (SQLException e) {
			System.err.println("Station database getAllStations error " + e.getMessage());
		}
		
		return stations;
		
	}

}
