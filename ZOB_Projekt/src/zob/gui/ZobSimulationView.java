package zob.gui;

import zob.datahandler.Bus;
import zob.datahandler.Station;
import zob.model.Passenger;
import zob.model.Person;
import zob.model.Route;

import java.util.List;

public class ZobSimulationView {
    public int ticks;

    public void displayRoutes (List<Route> routes){

    }

    public void displayBusses (List<Bus> busses){
        System.out.println("Businformationsservice");
        System.out.println("-------------------------");
        for(Bus bus : busses){
            System.out.println("Buskennung: " + bus.id);
            System.out.println("Route: " + bus.route.id);
            System.out.println("Station: " + bus.getCurrentStation().id);
            System.out.println("Pasagierliste:");
            this.displayPassengers(bus.passengers);
            System.out.println("-------------------------");
        }
    }

    public void displayStations (List<Station> stations){
        System.out.println("Alle Stationen");
        System.out.println("-------------------------");
        for(Station station : stations){
            System.out.print(station.id + "\t| " + (station.bus != null ? station.bus.id : "\t\t\tkein Bus\t\t") + "\t| Wartende: ");
            for(Person p: station.persons){
                System.out.print(" - " + p.name);
            }
            System.out.println("-");
        }
    }

    public void displayPassengers (List<Passenger> passengers){
        for (Passenger passenger : passengers){
            System.out.println("Name: " + passenger.name + " | Start: "+ passenger.start.id + " | Destination: " + passenger.destination.id);
        }
    }
}
