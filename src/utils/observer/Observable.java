package utils.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class Observable {
    List<Observer> observers = new ArrayList<>();

    /**
     * Add an observer
     * @param o
     */
    public void addObserver(Observer o){ if( !observers.contains(o)) observers.add(o);}

    /**
     * Remove an observer
     * @param o
     */
    public void removeObserver(Observer o) { observers.remove(o);}

    /**
     * Notifies all observers
     */
    public void notifyObservers(){
        new ArrayList<>(observers).forEach(Observer::update);
    }
}
