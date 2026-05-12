package zob.model;

import zob.datahandler.Station;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class Route {

    public String id;

    public List<Station> stations;

    public Route(String id){
        this.id = id;

        this.stations = new LinkedList<>();
    }

    public Station getStart(){
        return stations.getFirst();
    }

    public Station getEndStation(){
        return stations.getLast();
    }

    public int getStartIndex(){
        return stations.indexOf(stations.getFirst());
    }

    public String getEndName(){
        return this.stations.getLast().id;
    }

}
