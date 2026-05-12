package zob.gui;

import zob.database.BusController;
import zob.database.DBConnector;
import zob.database.RouteController;
import zob.database.StationController;
import zob.datahandler.Bus;
import zob.datahandler.Station;
import zob.datahandler.TickSubject;
import zob.datahandler.ZOB;
import zob.model.Passenger;
import zob.model.Route;

import java.util.*;

public class ZobSimulation {

    public static final double SPAWN_RATE_STATION = 0.1;
    public static final double SPAWN_RATE_ZOB = 3.5;
    public int personCount = 0;

    public List<ZOB> zobs;
    List<Route> routes ;
    List<Bus> busses;
    List<Station> stations;

    List<TickSubject> tickSubjects;

    ZobSimulationView view;

    public ZobSimulation(){
        this.zobs = new LinkedList<>();
        this.routes = new LinkedList<>();
        this.stations = new LinkedList<>();
        this.busses = new LinkedList<>();

        this.view = new ZobSimulationView();
        this.tickSubjects = new LinkedList<>();

        this.initialize();
    }

    public void nextTick(){

        for(TickSubject tickSubject : tickSubjects){
            tickSubject.tick();
        }


//
//
//        ZobSimulationView.....

        this.view.displayBusses(this.busses);
//        this.view.displayStations(this.stations);


        spawn();
    }
    public void initialize(){
    	
    	DBConnector.connect();
    	//System.exit(0);
    	
    	List <Station> test = RouteController.getAllStationsInRoute(2);
    	System.out.println(test);
    	
    	
    	List<Station> stations = StationController.getAllStations();
    	this.stations.addAll(stations);
    	this.tickSubjects.addAll(stations);
    	
    	List<Route> routes = RouteController.getAllRoutes();
    	this.routes.addAll(routes);
    	
    	List<Zob> zobs = ZobController.getAllZobs();
    	this.zob.addAll(zobs);
    	this.tickSubjects.addAll(zobs);
    	
    	List<Bus> busses = BusController.getAllBusses();
    	this.busses.addAll(busses);
    	this.tickSubjects.addAll(busses);

        //erstellen aller stationen zum beispiel 20
        for(int i = 0; i < 20; i++){
            Station station = new Station("Station: "+ i);
            this.stations.add(station);
            this.tickSubjects.add(station);
        }

        //erstellen der routen und zuweisung der stationen zu den routen
        Route r1 = new Route("Route 1 - Bremen -> Hamburg");
        r1.stations = this.stations.subList(0,10);

        Route r2 = new Route("Route 2 - Hamburg -> Bremen");
        r2.stations = this.stations.subList(0,10).reversed();

        Route r3 = new Route("Route 3 - Hamburg -> Flensburg");
        r3.stations = this.stations.subList(10,20);

        Route r4 = new Route("Route 4 - Flensburg -> Hamburg");
        r4.stations = this.stations.subList(10,20).reversed();


        //hinzufügen der routen zur simulation
        this.routes.add(r1);
        this.routes.add(r2);
        this.routes.add(r3);
        this.routes.add(r4);

        //erstellen der ZOB Stationen
        ZOB zob1 = new ZOB("Bremen");
        ZOB zob2 = new ZOB("Hamburg");
        ZOB zob3 = new ZOB("Flensburg");

        this.tickSubjects.add(zob1);
        this.tickSubjects.add(zob2);
        this.tickSubjects.add(zob3);

        zob1.stations.add(r1.getStart());
        zob2.stations.add(r2.getStart());
        zob2.stations.add(r3.getStart());
        zob3.stations.add(r4.getStart());

        zob1.addRoute(r1);
        zob2.addRoute(r2);
        zob2.addRoute(r3);
        zob3.addRoute(r4);

        this.zobs.add(zob1);
        this.zobs.add(zob2);
        this.zobs.add(zob3);

        for(ZOB zob : zobs){
            for(Station station : zob.stations){
                station.isZobStation = true;
            }
        }


        // erstellen von vier bussen für die Routem
        Bus bus1 = new Bus("Bus 1 Bremen -> Hamburg", 50, r1);
        Bus bus2 = new Bus("Bus 2 Hamburg -> Bremen", 50, r2);
        Bus bus4 = new Bus("Bus 4 Hamburg -> Flensburg", 50, r3);
        Bus bus3 = new Bus("Bus 3 Flensburg -> Hamburg", 50, r4);

        this.tickSubjects.add(bus1);
        this.tickSubjects.add(bus2);
        this.tickSubjects.add(bus3);
        this.tickSubjects.add(bus4);

        this.busses.add(bus1);
        this.busses.add(bus2);
        this.busses.add(bus3);
        this.busses.add(bus4);

//        r1.getStart().bus = bus1;
//        r2.getStart().bus = bus2;
//        r3.getStart().bus = bus3;
//        r4.getStart().bus = bus4;

        Passenger p1 = new Passenger("P1", stations.get(0), stations.get(9));
        p1.setTravel(getHops(r1, p1.start, p1.destination));
        Passenger p2 = new Passenger("P2", stations.get(3), stations.get(6));
        p2.setTravel(getHops(r1, p2.start, p2.destination));
        Passenger p3 = new Passenger("P3", stations.get(0), stations.get(11));
        p3.setTravel(getHops(r1, p3.start, p3.destination));
        Passenger p4 = new Passenger("P4", stations.get(19), stations.get(11));
        p4.setTravel(getHops(r4, p4.start, p4.destination));
        Passenger p5 = new Passenger("P5", stations.get(18), stations.get(4));
        p5.setTravel(getHops(r4, p5.start, p5.destination));





        this.stations.forEach(Station::tick);

//        Timer t = new Timer();
//
//        t.scheduleAtFixedRate(new TimerTask() {
//            @Override
//            public void run() {
//                nextTick();
//            }
//        }, 1000,1000);

    }

    public void spawn(){

        for(int i = 0; i < 20; i++){
            if(SPAWN_RATE_STATION > Math.random()){
                int startIndex = getRandomIndex(stations.size());
                int destIndex = getRandomIndex(stations.size());
                destIndex = startIndex == destIndex? (destIndex+1)%20 : destIndex;

                Station start = stations.get(startIndex);
                Station destination = stations.get(destIndex);

                Passenger nP = new Passenger("ranP-"+ personCount + " " + destination.id , start, destination);
                List<Station> hops = getHops(getStartRoute(nP.start, nP.destination), nP.start, nP.destination);

                nP.setTravel(hops);
                personCount++;
            }
        }

    }

    public int getRandomIndex (int lim){
        return (int)((Math.random()*lim)+1) % lim;
    }

    public Route getStartRoute(Station start, Station destination){
        Route res = null;
        for(Route route : this.routes){
            int rStartIndex = route.stations.indexOf(start);
            int rDestIndex = route.stations.indexOf(route.getEndStation());
            if(rStartIndex >= 0){
                if(rDestIndex > rStartIndex){
                    res = route;
                }
                else{
                    res = this.routes.get((this.routes.indexOf(route)+1)%this.routes.size());
                }
            }
        }
        return res;
    }

    public List<Station> getHops(Route route,Station start, Station destination){
        List<Station> res = new LinkedList<>();
        res.add(start);
        if(route.stations.contains(destination)){
            res.add(destination);
        }
        else{
            res.add(route.getEndStation());
            ZOB zob = getZOBByStation(route.getEndStation());
            for(Route r : zob.routes){
                if(r.stations.contains(destination)){
                    res.add(r.getStart());
                    res.add(destination);
                    break;
                }
            }
        }
        if(res.size()% 2 == 1){
            res.removeLast();
        }
        return res;
    }

    public ZOB getZOBByStation(Station station){
        for(ZOB zob : zobs){
            if(zob.stations.contains(station)){
                return zob;
            }
        }
        return null;
    }

    public static void main(String ...strings ) {
        ZobSimulation zs = new ZobSimulation();
        Scanner scan = new Scanner(System.in);
        while(!scan.nextLine().equals("E") ){
            zs.nextTick();
        }
    }
}
