import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

class SistemaDePedidos{
    private final EventBus bus;
    private final AtomicInteger siguiente = new AtomicInteger(1);

    public SistemaDePedidos(EventBus bus) {
        this.bus = bus;
    }

    public String realizarPedido(String mesaId,List<String> items){
        String pedidoId="pedido_"+siguiente.getAndIncrement();
        PedidoRealizadoEvent event = new PedidoRealizadoEvent(pedidoId,mesaId,items);
        System.out.println("PedidoRealizadoEvent: "+event);
        bus.publicar(event);
        return pedidoId;
    }
}

class Barra{
    private final EventBus bus;

    public Barra(EventBus bus) {
        this.bus = bus;
        bus.suscribir(PedidoRealizadoEvent.class,this::onPedidoRealizado);
    }
    private void onPedidoRealizado(Event event){
        PedidoRealizadoEvent realizado = (PedidoRealizadoEvent) event;
        boolean bebida=realizado.getItems().stream().anyMatch(item->esBebida(item));
        if(bebida){
            System.out.println("Preparando bebida...");
            new Thread(()->{
                try{
                    Thread.sleep(2000);
                    realizado.getItems().stream().filter(Barra::esBebida).forEach(beb->{
                        BebidaServidaEvent bebidaEv=new BebidaServidaEvent(realizado.getMesaId(),beb);
                        System.out.println("BebidaServidaEvent: "+bebidaEv);
                    });
                }catch(InterruptedException ex){
                    Thread.currentThread().interrupt();
                }
            },"Barra-Worker-"+realizado.getPedidoId()).start();
        }
    }

    private static boolean esBebida(String item){
        String texto=item.toLowerCase();
        return texto.contains("cerveza")||texto.contains("vino")||texto.contains("refresco")
                || texto.contains("agua");
    }
}

class Cocina{
    private final EventBus bus;
    public Cocina(EventBus bus) {
        this.bus = bus;
        bus.suscribir(PedidoRealizadoEvent.class,this::onPedidoRealizado);
    }
    private void onPedidoRealizado(Event event){
        PedidoRealizadoEvent realizado = (PedidoRealizadoEvent) event;
        List<String> platos=new ArrayList<>();
        for(String plato:realizado.getItems()){
            if(esComida(plato)){
                platos.add(plato);
            }
        }
        if(!platos.isEmpty()){
            System.out.println("Preparando comida...");
            new Thread(()->{
                try{
                    Thread.sleep(5000);
                    for(String plato:platos){
                        ComidaPreparadaEvent comida=new ComidaPreparadaEvent(realizado.getPedidoId(),plato);
                        System.out.println("ComidaPreparadaEvent: "+comida);
                        bus.publicar(comida);
                    }
                }catch(InterruptedException ex){
                    Thread.currentThread().interrupt();
                }
            },"Cocina-Worker-"+realizado.getPedidoId()).start();
        }
    }
    private static boolean esComida(String plato){
        String texto=plato.toLowerCase();
        return texto.contains("hamburguesa")||texto.contains("pizza")||texto.contains("alitas")
                || texto.contains("ensalada") || texto.contains("nuggets");
    }
}

class Banda{
    private final EventBus bus;
    private final String nombreBanda;
    private final ScheduledExecutorService executor=Executors.newSingleThreadScheduledExecutor();
    private final List<Song>playlist=new ArrayList<>();
    private final Random rnd=new Random();

    private static class Song{
        final String titulo;
        final int duracion;
        Song(String titulo, int duracion){
            this.titulo=titulo;
            this.duracion=duracion;
        }
    }
    public Banda(EventBus bus, String nombreBanda){
        this.bus = bus;
        this.nombreBanda=nombreBanda;
    }
    public void agregarCancion(String titulo, int duracion){
        playlist.add(new Song(titulo, duracion));
    }
    public void playAutomatico(int segundos){
        executor.scheduleAtFixedRate(()->{
            if(!playlist.isEmpty()){
                Song song=playlist.get(rnd.nextInt(playlist.size()));
                playSong(song.titulo,song.duracion);
            }
        },1,segundos,TimeUnit.SECONDS);
    }
    public void playSong(String titulo, int duracion){
        BandaTocandoEvent banda=new BandaTocandoEvent(nombreBanda,titulo,duracion);
        System.out.println("BandaTocandoEvent: "+banda);
        bus.publicar(banda);
    }
    public void shutdown(){
        executor.shutdown();
    }
}

class SistemaDeSonido{
    public SistemaDeSonido(EventBus bus) {
        bus.suscribir(BandaTocandoEvent.class,this::onBandaTocando);
    }
    private void onBandaTocando(Event event){
        BandaTocandoEvent banda=(BandaTocandoEvent) event;
        System.out.println("Ajustando ecualizador para: "+banda.getNombreCancion());
    }
}

class PanelLed{
    //colores
    private static final String NORMAL="\u001B[0m";
    private static final String RED="\u001B[31m";
    private static final String YELLOW="\u001B[33m";
    private static final String GREEN="\u001B[32m";
    private static final String BLUE="\u001B[34m";

    public PanelLed(EventBus bus){
        bus.suscribir(Event.class,this::onAnyEvent);
    }
    private void onAnyEvent(Event event){
        if(event instanceof BebidaServidaEvent){
            BebidaServidaEvent bebida=(BebidaServidaEvent) event;
            System.out.println(RED+"[PANEL LED] ¡Nueva bebida servida en la Mesa "+bebida.getMesaId()+"!"+NORMAL);
        }else if(event instanceof ComidaPreparadaEvent){
            ComidaPreparadaEvent comida=(ComidaPreparadaEvent) event;
            System.out.println(YELLOW+"[PANEL LED] ¡Plato listo para el pedido "+comida.getPedidoId()+"!"+NORMAL);
        }else if(event instanceof PedidoRealizadoEvent){
            PedidoRealizadoEvent pedido=(PedidoRealizadoEvent) event;
            System.out.println(GREEN+"[PANEL LED] ¡Pedido listo para el pedido "+pedido.getPedidoId()+"!"+NORMAL);
        }else if(event instanceof BandaTocandoEvent){
            BandaTocandoEvent banda=(BandaTocandoEvent) event;
            System.out.println(BLUE+"[PANEL LED]"+banda.getNombreCancion()+" | "+banda.getNombreBanda()+NORMAL);
        }else{
            System.out.println("[PANEL LED] Evento: "+event);
        }
    }
}

//BONUS
class SistemaDeHumo{
    public SistemaDeHumo(EventBus bus) {
        bus.suscribir(BandaTocandoEvent.class,this::onBandaTocando);
    }
    private void onBandaTocando(Event event){
        BandaTocandoEvent banda=(BandaTocandoEvent) event;
        if("Through the Fire and Flames".equalsIgnoreCase(banda.getNombreCancion())){
            System.out.println("Activando sistema de humo para la canción...");
        }
    }
}