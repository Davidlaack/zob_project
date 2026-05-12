package zob.datahandler;

import zob.gui.ZobSimulation;
import zob.model.Route;

import java.util.LinkedList;
import java.util.List;

public class ZOB extends Station implements TickSubject {

    public String id;
    public List<Station> stations;

    public List<Route> routes;

    public ZOB(String id){
        super(id);

        this.stations = new LinkedList<Station>();
        this.routes = new LinkedList<>();
    }

    @Override
    public void tick() {

    }

    @Override
    public boolean equals(Object o){
        if(!(o instanceof Station) && !(o instanceof ZOB)) return false;

        boolean res = super.equals(o);

        if(res) return res;

        res = this.stations.contains(o);
        return res;
    }

    public void addRoute(Route route){
        if(route != null && this.stations.contains(route.getStart())){
            this.routes.add(route);
        }
    }


}
