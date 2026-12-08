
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
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author PERSONAL
 */
public class GestorArchivos {
    private static final String SEPARADOR_CSV = ",";

    public void guardarEnCSV(String rutaArchivo, List<ContenidoAudiovisual> contenidos) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            bw.write("TIPO,TITULO,DURACION,GENERO,EXTRA1,EXTRA2,EXTRA3,EXTRA4");
            bw.newLine();

            for (ContenidoAudiovisual c : contenidos) {
                bw.write(convertirACsv(c));
                bw.newLine();
            }
        }
    }

    public List<ContenidoAudiovisual> cargarDesdeCSV(String rutaArchivo) throws IOException {
        List<ContenidoAudiovisual> lista = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            int numLinea = 0;

            while ((linea = br.readLine()) != null) {
                numLinea++;
                linea = linea.trim();
                if (linea.isEmpty() || (numLinea == 1 && linea.toUpperCase().startsWith("TIPO,"))) {
                    continue;
                }
                try {
                    lista.add(parsearLineaCsv(linea));
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Error CSV en línea " + numLinea + ": " + ex.getMessage(), ex);
                }
            }
        }
        return lista;
    }

    private String convertirACsv(ContenidoAudiovisual c) {
        if (c instanceof Pelicula) {
            Pelicula p = (Pelicula) c;
            return String.join(SEPARADOR_CSV,
                    "PELICULA",
                    p.getTitulo(),
                    String.valueOf(p.getDuracionMinutos()),
                    p.getGenero(),
                    p.getEstudio() != null ? p.getEstudio() : "Independiente");
        } else if (c instanceof SerieDeTV) {
            SerieDeTV s = (SerieDeTV) c;
            return String.join(SEPARADOR_CSV,
                    "SERIE",
                    s.getTitulo(),
                    String.valueOf(s.getDuracionMinutos()),
                    s.getGenero());
        } else if (c instanceof Documental) {
            Documental d = (Documental) c;
            return String.join(SEPARADOR_CSV,
                    "DOCUMENTAL",
                    d.getTitulo(),
                    String.valueOf(d.getDuracionMinutos()),
                    d.getGenero(),
                    d.getTema() != null ? d.getTema() : "General");
        }
        throw new IllegalArgumentException("Tipo de contenido no soportado para CSV");
    }

    private ContenidoAudiovisual parsearLineaCsv(String linea) {
        String[] partes = linea.split(SEPARADOR_CSV, -1);
        if (partes.length < 4) {
            throw new IllegalArgumentException("Se requieren al menos 4 columnas CSV");
        }

        String tipo = partes[0].trim().toUpperCase();
        String titulo = partes[1].trim();
        double duracion = Double.parseDouble(partes[2].trim());
        String genero = partes[3].trim();

        switch (tipo) {
            case "PELICULA":
                String estudio = partes.length > 4 && !partes[4].trim().isEmpty() ? partes[4].trim() : "Independiente";
                Pelicula pelicula = new Pelicula(titulo, duracion, genero, estudio);
                if (partes.length > 5 && !partes[5].trim().isEmpty()) {
                    String nacionalidad = partes.length > 6 ? partes[6].trim() : "No especificada";
                    pelicula.agregarActor(new Actor(partes[5].trim(), nacionalidad));
                }
                return pelicula;

            case "SERIE":
                SerieDeTV serie = new SerieDeTV(titulo, duracion, genero);
                int temp = partes.length > 4 && !partes[4].trim().isEmpty() ? Integer.parseInt(partes[4].trim()) : 1;
                int eps = partes.length > 5 && !partes[5].trim().isEmpty() ? Integer.parseInt(partes[5].trim()) : 1;
                serie.agregarTemporada(new Temporada(temp, eps));
                return serie;

            case "DOCUMENTAL":
                String tema = partes.length > 4 && !partes[4].trim().isEmpty() ? partes[4].trim() : "General";
                Documental doc = new Documental(titulo, (int) duracion, genero, tema);
                if (partes.length > 5 && !partes[5].trim().isEmpty()) {
                    String esp = partes.length > 6 ? partes[6].trim() : "General";
                    String anos = partes.length > 7 ? partes[7].trim() : "0";
                    doc.agregarInvestigador(new Investigador(partes[5].trim(), esp, anos));
                }
                return doc;

            default:
                throw new IllegalArgumentException("Tipo CSV desconocido: " + tipo);
        }
    }
}
