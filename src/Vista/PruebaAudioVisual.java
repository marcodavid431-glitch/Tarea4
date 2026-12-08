package Vista;
import Controlador.ContenidoControlador;
import Modelo.ContenidoAudiovisual;
import Modelo.Documental;
import Modelo.Pelicula;
import Modelo.Podcats;
import Modelo.SerieDeTV;
import Modelo.Temporada;
import Modelo.VideoJuego;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class PruebaAudioVisual {

    private final ContenidoControlador controlador;
    private final Scanner scanner;

    public PruebaAudioVisual(ContenidoControlador controlador) {
        this.controlador = controlador;
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        ContenidoControlador controlador = new ContenidoControlador();
        PruebaAudioVisual vista = new PruebaAudioVisual(controlador);
        vista.ejecutar();
    }

    public void ejecutar() {
        int opcion;
        do {
            mostrarMenuPrincipal();
            opcion = leerEntero("Seleccione una opcion: ");
            procesarOpcionPrincipal(opcion);
        } while (opcion != 8);

        System.out.println("Saliendo del sistema");
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n SISTEMA DE CONTENIDO AUDIOVISUAL (MVC) ");
        System.out.println("1) Registrar Pelicula");
        System.out.println("2) Registrar Serie de TV");
        System.out.println("3) Registrar Documental");
        System.out.println("4) Registrar Podcast");
        System.out.println("5) Registrar Videojuego");
        System.out.println("6) Listar contenidos registrados");
        System.out.println("7) Archivos (CSV / TXT / Factura)");
        System.out.println("8) Salir");
    }

    private void procesarOpcionPrincipal(int opcion) {
        try {
            switch (opcion) {
                case 1 -> registrarPelicula();
                case 2 -> registrarSerie();
                case 3 -> registrarDocumental();
                case 4 -> registrarPodcast();
                case 5 -> registrarVideojuego();
                case 6 -> listarContenidos();
                case 7 -> menuArchivos();
                case 8 -> { /* Salir */ }
                default -> System.out.println("Opcion invalida.");
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("Error de datos: " + ex.getMessage());
        }
    }

    private void registrarPelicula() {
        String titulo = leerTexto("Titulo: ");
        double duracion = leerDecimal("Duracion en minutos: ");
        String genero = leerTexto("Genero: ");
        String estudio = leerTexto("Estudio / Productora: ");

        Pelicula pelicula = new Pelicula(titulo, duracion, genero, estudio);
        controlador.agregarContenido(pelicula);
        System.out.println("Pelicula registrada correctamente.");
    }

    private void registrarSerie() {
        String titulo = leerTexto("Titulo de la serie: ");
        double duracion = leerDecimal("Duracion promedio por episodio (min): ");
        String genero = leerTexto("Genero: ");

        SerieDeTV serie = new SerieDeTV(titulo, duracion, genero);
        int cantidadTemporadas = leerEntero("Cuantas temporadas desea agregar?: ");
        for (int i = 0; i < cantidadTemporadas; i++) {
            int numTemp = leerEntero("Numero de temporada: ");
            int episodios = leerEntero("Cantidad de episodios: ");
            serie.agregarTemporada(new Temporada(numTemp, episodios));
        }

        controlador.agregarContenido(serie);
        System.out.println("Serie registrada correctamente.");
    }

    private void registrarDocumental() {
        String titulo = leerTexto("Titulo del documental: ");
        double duracion = leerDecimal("Duracion en minutos: ");
        String genero = leerTexto("Genero: ");
        String tema = leerTexto("Tema: ");

        Documental documental = new Documental(titulo, (int) duracion, genero, tema);
        controlador.agregarContenido(documental);
        System.out.println("Documental registrado correctamente.");
    }

    private void registrarPodcast() {
        String titulo = leerTexto("Titulo del podcast: ");
        double duracion = leerDecimal("Duracion en minutos: ");
        String genero = leerTexto("Genero: ");

        Podcats podcast = new Podcats(titulo, duracion, genero);
        controlador.agregarContenido(podcast);
        System.out.println("Podcast registrado correctamente.");
    }

    private void registrarVideojuego() {
        String titulo = leerTexto("Titulo del videojuego: ");
        double duracion = leerDecimal("Duracion estimada (min): ");
        String genero = leerTexto("Genero: ");

        VideoJuego juego = new VideoJuego(titulo, duracion, genero);
        controlador.agregarContenido(juego);
        System.out.println("Videojuego registrado correctamente.");
    }

    private void listarContenidos() {
        List<ContenidoAudiovisual> lista = controlador.listarContenidos();
        if (lista.isEmpty()) {
            System.out.println("No hay contenidos registrados.");
            return;
        }
        System.out.println("\n--- CONTENIDOS REGISTRADOS ---");
        for (ContenidoAudiovisual c : lista) {
            System.out.println(c.getClass().getSimpleName()
                    + " | " + c.getTitulo()
                    + " | " + c.getGenero()
                    + " | " + c.getDuracionMinutos()+ " min");
      
    }  }

    private void menuArchivos() {
        System.out.println("\n--- OPCIONES DE ARCHIVOS ---");
        System.out.println("1) Cargar desde CSV");
        System.out.println("2) Guardar en CSV");
        System.out.println("3) Importar desde TXT (separado por ';')");
        System.out.println("4) Generar factura TXT");
        int op = leerEntero("Elija una opcion: ");

        try {
            switch (op) {
                case 1 : {
                    String ruta = leerTexto("Ruta del archivo CSV: ");
                    controlador.cargarDesdeCsv(ruta);
                    System.out.println("Datos cargados desde CSV.");
                }
                case 2 : {
                    String ruta = leerTexto("Ruta de salida CSV: ");
                    controlador.guardarEnCsv(ruta);
                    System.out.println("Datos guardados en CSV.");
                }
                case 3 : {
                    String ruta = leerTexto("Ruta del archivo TXT: ");
                    controlador.importarDesdeTxt(ruta);
                    System.out.println("Datos importados desde TXT.");
                }
                case 4 :{
                    String ruta = leerTexto("Ruta de salida de factura TXT: ");
                    controlador.exportarFacturaTxt(ruta);
                    System.out.println("Factura TXT generada.");
                }
                default : System.out.println("Opcion invalida.");
            }
            // Manejo de excepcion 
        } catch (IOException ex) {
            System.out.println("Error de archivo: " + ex.getMessage());
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                return valor;
            } catch (NumberFormatException ex) {
                System.out.println("Ingrese un numero entero valido.");
            }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim());
                return valor;
            } catch (NumberFormatException ex) {
                System.out.println("Ingrese un numero decimal valido (ej. 120 o 95.5).");
            }
        }
    }
}