import java.util.*;
public class Main {
    public static void main(String[] args) throws InterruptedException {
        EventBus bus = new EventBus();

        PanelLed panelLed = new PanelLed(bus);
        SistemaDeSonido sonido = new SistemaDeSonido(bus);
        Barra barra = new Barra(bus);
        Cocina cocina = new Cocina(bus);
        SistemaDePedidos pedidos = new SistemaDePedidos(bus);

        Banda banda = new Banda(bus, "Los Seguidores de Dijkstra");
        banda.agregarCancion("El Algoritmo del Amor", 180);
        banda.agregarCancion("Balada de los Grafos", 200);
        banda.playAutomatico(8);

        List<String> items = Arrays.asList("cerveza", "hamburguesa");
        String pedidoId = pedidos.realizarPedido("Mesa 5", items);

        banda.playSong("El Algoritmo del Amor", 180);
        Thread.sleep(7000);

        SistemaDeHumo humo = new SistemaDeHumo(bus);

        banda.playSong("Through the Fire and Flames", 400);

        Thread.sleep(3000);

        banda.shutdown();

        System.out.println("Programa finalizado.");
    }
}
