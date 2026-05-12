package zob.datahandler;

import zob.model.Passenger;
import zob.model.Person;
import zob.model.exceptions.BusIsFullException;
import zob.model.exceptions.StationBusOccupiedException;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class Station implements TickSubject{

    public String id;

    public List<Person> persons;
    public Bus bus;
    public boolean isZobStation = false;

    public Station(String id){
        this.id = id;

        this.persons = new LinkedList<>();
    }


    public List<Passenger> leaveBus(){
        List <Passenger> passengers = new LinkedList<>();
        if(this.bus != null){
            passengers.addAll(bus.passengerExit());
            if(!passengers.isEmpty()){
                for(Passenger passenger : passengers){
                    if(passenger.setNextSection()){
                        passenger.start.persons.add(passenger);
                        this.persons.remove(passenger);
                        passengers.set(passengers.indexOf(passenger), null );
                    }
//                  else{
//                       this.persons.remove(passenger);
//                  }
                }
            }
        }
        passengers.removeIf(Objects::isNull);
        return passengers;
    }

    public void busEnterStation (Bus bus) throws StationBusOccupiedException {
        if(this.bus != null){
            throw new StationBusOccupiedException("Es ist bereits ein Bus in Haltestelle " + this.id);
        }
        this.bus = bus;
    }

    @Override
    public void tick() {
        if(this.bus != null){
            // leave bus
            this.persons.addAll(leaveBus());

            // enter bus
            // list of remaining stations of route
            List<Station> nextStations = bus.route.stations.subList(bus.station +1,bus.route.stations.size());

            //list of passengers to enter the bus
            List<Passenger> enteringPassangers  = this.persons.stream()
                    // filter all passengers from persons
                    .filter(person -> person instanceof Passenger)
                    // typecast them to Passengers
                    .map(person -> (Passenger) person)
                    // filter all persons who can reach their destination with that bus
                    .filter(passenger -> nextStations.contains(passenger.destination))
                    .toList();

            // put filtered passengers in bus
            for(Passenger passenger : enteringPassangers){
                // if successful remove them from the persons list of the station
                try {
                    if(bus.passengerEnter(passenger)){
                        this.persons.remove(passenger);
                    }
                }
                catch (BusIsFullException e){
                    System.err.println("Der Bus " + bus.id + " ist bereits voll");
                }
            }

//            if(!this.persons.isEmpty()){
//                this.persons.forEach(person -> {
//                    if(person instanceof Passenger){
//                        Passenger passenger =(Passenger) person;
//                        if(passenger.setNextSection()){
//                            passenger.start.persons.add(passenger);
//                            this.persons.remove(passenger);
//                        }
//                        else{
//                            this.persons.remove(passenger);
//                        }
//                    }
//                });
//            }


        }
        this.bus = null;
    }
}
