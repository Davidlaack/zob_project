package zob.datahandler;

import zob.model.Passenger;
import zob.model.Route;
import zob.model.exceptions.BusIsFullException;
import zob.model.exceptions.StationBusOccupiedException;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Bus implements TickSubject{
    public String id;
    public int maxPassengers;

    public Route route;

    public int station;

    public Station defaultStation = new Station("Betriebshof");

    public List<Passenger> passengers;


    public Bus ( String id, int maxPassengers){
        this.id = id;
        this.maxPassengers = maxPassengers;
        this.route = null;
        this.station = Integer.parseInt(null);
        this.passengers = new LinkedList<>();
    }

    public Bus(String id, int maxPassengers, Route route){
        this.id = id;
        this.maxPassengers = maxPassengers;
        this.setRoute(route);
        this.passengers = new LinkedList<>();
    }


    public boolean passengerEnter(Passenger passenger) throws BusIsFullException{
        if(this.passengers.size() < this.maxPassengers){
            this.passengers.add(passenger);
            return true;
        }
        throw new BusIsFullException("Der Bus ist voll");
    }
    public boolean passengerEnter(List<Passenger> passengers){
        return false;
    }

    public List<Passenger> passengerExit(){
        List<Passenger> exitingPassengers = new LinkedList<>();

        for(Passenger passenger : this.passengers){
            if(this.route.stations.get(this.station).equals(passenger.destination)){
                exitingPassengers.add(passenger);
            }
        }

        for(Passenger passenger : exitingPassengers){
            this.passengers.remove(passenger);
        }

        return exitingPassengers;
    }

    public void setRoute(Route route){
        if(route != null){
            this.route = route;
            this.station = -1;
            this.route.getStart().bus = this;
        }

    }

    @Override
    public void tick() {
        try {
            this.station ++;
            Station currentStation = this.route.stations.get(this.station);

            try{

                currentStation.busEnterStation(this);
            }
            catch(StationBusOccupiedException e){
                this.station--;
            }
        }
        catch (IndexOutOfBoundsException e){
            this.station = -1;
            System.out.println("Bus " + this.id + " ist an der Endhaltestelle angekommen");
        }
    }

    public Station getCurrentStation() {
        return this.station < 0 ? defaultStation : this.route.stations.get(this.station);
    }
}
