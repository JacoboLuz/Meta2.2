import java.util.*;
import java.util.concurrent.*;

final class PedidoRealizadoEvent implements Event{
    private final String mesaId;
    private final String pedidoId;
    private final List<String> items;
    public PedidoRealizadoEvent(String mesaId, String pedidoId, List<String> items){
        this.mesaId=Objects.requireNonNull(mesaId);
        this.pedidoId=Objects.requireNonNull(pedidoId);
        this.items=Collections.unmodifiableList(new ArrayList<>(Objects.requireNonNull(items)));
    }
    public String getMesaId() {
        return mesaId;
    }
    public String getPedidoId() {
        return pedidoId;
    }
    public List<String> getItems() {
        return items;
    }

    @Override
    public String toString() {
        return "PedidoRealizadoEvent{" +
                "mesaId='" + mesaId + '\'' +
                ", pedidoId='" + pedidoId + '\'' +
                ", items=" + items +
                '}';
    }
}

final class BebidaServidaEvent implements Event{
    private final String mesaId;
    private final String bebida;
    public BebidaServidaEvent(String mesaId, String bebida){
        this.mesaId=Objects.requireNonNull(mesaId);
        this.bebida=Objects.requireNonNull(bebida);
    }
    public String getMesaId() {
        return mesaId;
    }
    public String getBebida() {
        return bebida;
    }

    @Override
    public String toString() {
        return "BebidaServidaEvent{" +
                "mesaId='" + mesaId + '\'' +
                ", bebida='" + bebida + '\'' +
                '}';
    }
}

final class ComidaPreparadaEvent implements Event{
    private final String pedidoId;
    private final String plato;

    public ComidaPreparadaEvent(String pedidoId, String plato){
        this.pedidoId=Objects.requireNonNull(pedidoId);
        this.plato=Objects.requireNonNull(plato);
    }
    public String getPedidoId() {
        return pedidoId;
    }
    public String getPlato() {
        return plato;
    }

    @Override
    public String toString() {
        return "ComidaPreparadaEvent{" +
                "pedidoId='" + pedidoId + '\'' +
                ", plato='" + plato + '\'' +
                '}';
    }
}

final class BandaTocandoEvent implements Event{
    private final String nombreBanda;
    private final String nombreCancion;
    private final int duracion;

    public BandaTocandoEvent(String nombreBanda, String nombreCancion, int duracion){
        this.nombreBanda=Objects.requireNonNull(nombreBanda);
        this.nombreCancion=Objects.requireNonNull(nombreCancion);
        this.duracion=duracion;
    }
    public String getNombreBanda() {
        return nombreBanda;
    }
    public String getNombreCancion() {
        return nombreCancion;
    }
    public int getDuracion() {
        return duracion;
    }

    @Override
    public String toString() {
        return "BandaTocandoEvent{" +
                "nombreBanda='" + nombreBanda + '\'' +
                ", nombreCancion='" + nombreCancion + '\'' +
                ", duracion=" + duracion +
                '}';
    }
}
