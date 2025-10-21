import java.util.*;
import java.util.concurrent.*;

public class EventBus {
    private final ConcurrentMap<Class<?>,CopyOnWriteArrayList<EventListener>> listeners=new ConcurrentHashMap<>();

    public void suscribir(Class<?> eventType, EventListener listener) {
        listeners.computeIfAbsent(eventType,k->new CopyOnWriteArrayList<>()).add(listener);
    }
    public void desuscribir(Class<?> eventType, EventListener listener) {
        CopyOnWriteArrayList<EventListener> eventListeners=listeners.get(eventType);
        if(eventListeners!=null) {
            eventListeners.remove(listener);
        }
    }
    public void publicar(Event event) {
        for (Map.Entry<Class<?>, CopyOnWriteArrayList<EventListener>> entry : listeners.entrySet()) {
            Class<?> suscribedType = entry.getKey();
            if (suscribedType.isAssignableFrom(event.getClass())) {
                for (EventListener eventListener : entry.getValue()) {
                    try {
                        eventListener.onEvent(event);
                    } catch (Throwable e) {
                        System.err.println("Error al publicar evento.");
                        e.printStackTrace();
                    }
                }
            }
        }
    }

}
