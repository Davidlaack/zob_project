package zob.model;

import zob.datahandler.Station;

import java.util.List;

public class Passenger extends Person{

    public Station start;
    public Station destination;

    public List<Station> travel;

    public Passenger(String name, Station start, Station destination){
        super(name);
        this.start = start;
        this.destination = destination;

        this.start.persons.add(this);
    }

    public void setTravel(List<Station> travel){
        this.start = travel.removeFirst();
        this.destination = travel.removeFirst();
        this.travel = travel;
    }

    public boolean setNextSection(){
        if(travel.isEmpty()){
            return false;
        }
        else{
            this.start = travel.removeFirst();
            this.destination = travel.removeFirst();
            return true;
        }
    }
}
