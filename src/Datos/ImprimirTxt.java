package Datos;
import Modelo.Actor;
import Modelo.ContenidoAudiovisual;
import Modelo.Documental;
import Modelo.Investigador;
import Modelo.Pelicula;
import Modelo.SerieDeTV;
import Modelo.Temporada;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Marco David
 */
public class ImprimirTxt {
    private static final String SEPARADOR = ";";

    public List<ContenidoAudiovisual> leerDesdeTxt(String rutaArchivo) throws IOException {
        List<ContenidoAudiovisual> contenidos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            int numeroLinea = 0;

            while ((linea = br.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                try {
                    ContenidoAudiovisual item = parsearLinea(linea);
                    contenidos.add(item);
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Error de formato en línea " + numeroLinea + ": " + ex.getMessage(), ex);
                }
            }
        }

        return contenidos;
    }

    public void generarFacturaTxt(String rutaSalida, List<ContenidoAudiovisual> contenidos) throws IOException {
        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaSalida))) {
            bw.write("----------------------------------------------------------");
            bw.newLine();
            bw.write("         COMPROBANTE / FACTURA DE CONTENIDO AUDIOVISUAL   ");
            bw.newLine();
            bw.write("Fecha de emision: " + fechaHora);
            bw.newLine();
            bw.write("----------------------------------------------------------");
            bw.newLine();
            bw.write(String.format("%-4s | %-10s | %-22s | %-8s%n", "ID", "TIPO", "TITULO", "DUR(min)"));
            bw.write("----------------------------------------------------------");
            bw.newLine();

            double duracionTotal = 0.0;

            for (ContenidoAudiovisual c : contenidos) {
            String tipo = c.getClass().getSimpleName().toUpperCase();
             bw.write(String.format("%-10s | %-22s | %-8.1f%n",
            tipo,
            recortarTexto(c.getTitulo(), 22),
            c.getDuracionMinutos()));
             duracionTotal += c.getDuracionMinutos();
}

            bw.write("----------------------------------------------------------");
            bw.newLine();
            bw.write("Total de registros: " + contenidos.size());
            bw.newLine();
            bw.write("Duracion total acumulada (min): " + duracionTotal);
            bw.newLine();
            bw.write("==========================================================");
            bw.newLine();
        }
    }

    private ContenidoAudiovisual parsearLinea(String linea) {
        String[] partes = linea.split(SEPARADOR, -1);
        if (partes.length < 5) {
            throw new IllegalArgumentException("Se esperan al menos 5 campos separados por ';'");
        }

        String tipo = partes[0].trim().toUpperCase();
        int id = Integer.parseInt(partes[1].trim());
        String titulo = partes[2].trim();
        int duracion = Integer.parseInt(partes[3].trim());
        String genero = partes[4].trim();

        switch (tipo) {
            case "PELICULA":
                String estudio = partes.length > 5 ? partes[5].trim() : "Independiente";
                Pelicula pelicula = new Pelicula( titulo, duracion, genero, estudio);
                if (partes.length > 6 && !partes[6].trim().isEmpty()) {
                    String nacionalidad = partes.length > 7 ? partes[7].trim() : "No especificada";
                    pelicula.agregarActor(new Actor(partes[6].trim(), nacionalidad));
                }
                return pelicula;

            case "SERIE":
                SerieDeTV serie = new SerieDeTV( titulo, duracion, genero);
                int numTemporadas = partes.length > 5 && !partes[5].trim().isEmpty()
                        ? Integer.parseInt(partes[5].trim()) : 1;
                int episodios = partes.length > 6 && !partes[6].trim().isEmpty()
                        ? Integer.parseInt(partes[6].trim()) : 1;
                serie.agregarTemporada(new Temporada(numTemporadas, episodios));
                return serie;

            case "DOCUMENTAL":
                String tema = partes.length > 5 ? partes[5].trim() : "General";
                Documental documental = new Documental( titulo, duracion, genero, tema);
                    if (partes.length > 6 && !partes[6].trim().isEmpty()) {
                        String nombreInvestigador = partes[6].trim();
                        String especialidad = partes.length > 7 && !partes[7].trim().isEmpty()
                        ? partes[7].trim() : "General";
                        String anosLab = partes.length > 8 && !partes[8].trim().isEmpty()
                        ? partes[8].trim() : "0";
                        documental.Investigador(new Investigador(nombreInvestigador, especialidad, anosLab));
                    }
            return documental;

            default:
                throw new IllegalArgumentException("Tipo no soportado: " + tipo);
        }
    }

    private String recortarTexto(String texto, int max) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= max ? texto : texto.substring(0, max - 3) + "...";
    }
}
