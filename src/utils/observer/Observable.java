package utils.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable {
    List<Observer> observers = new ArrayList<>();
    public void addObserver(Observer o){ if( !observers.contains(o)) observers.add(o);}
    public void removeObserver(Observer o) { observers.remove(o);}
    public void notifyObservers(){
        new ArrayList<>(observers).forEach(Observer::update);
    }
}
