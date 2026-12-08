
package Controlador;
import Datos.GestorArchivos;
import Datos.ImprimirTxt;
import Modelo.ContenidoAudiovisual;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/**
 *
 * @author PERSONAL
 */
public class ContenidoControlador {
    // Lista en memoria que almacena los contenidos audiovisuales gestionados
    private final List<ContenidoAudiovisual> contenidos;
    // Componente encargado de la lectura y escritura de archivos CSV
    private final GestorArchivos gestorArchivos;
    // Componente encargado de la importacion y generación de reportes/facturas en TXT
    private final ImprimirTxt imprimirTxt;
    //Constructor por defecto
    
    public ContenidoControlador() {
        this(new ArrayList<>(), new GestorArchivos(), new ImprimirTxt());
    }
    //Constructor parametrizado para inyectar la lista y las dependencias de datos 
    public ContenidoControlador(
            List<ContenidoAudiovisual> contenidos,
            GestorArchivos gestorArchivos,
            ImprimirTxt imprimirTxt) {
        if (contenidos == null || gestorArchivos == null || imprimirTxt == null) {
            throw new IllegalArgumentException("Las dependencias del controlador no pueden ser nulas");
        }
        this.contenidos = contenidos;
        this.gestorArchivos = gestorArchivos;
        this.imprimirTxt = imprimirTxt;
    }
    //Agrega un nuevo elemento de contenido audiovisual a la colección en memoria
    public void agregarContenido(ContenidoAudiovisual contenido) {
        if (contenido == null) {
            throw new IllegalArgumentException("El contenido audiovisual no puede ser nulo");
        }
        contenidos.add(contenido);
    }

    public List<ContenidoAudiovisual> listarContenidos() {
        return Collections.unmodifiableList(contenidos);
    }
    //Busca un contenido audiovisual por su título 
    public ContenidoAudiovisual buscarPorTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return null;
        }
        String buscado = titulo.trim();
        for (ContenidoAudiovisual c : contenidos) {
            if (c.getTitulo() != null && c.getTitulo().equalsIgnoreCase(buscado)) {
                return c;
            }
        }
        return null;
    }
    //Carga contenidos desde un archivo CSV
    public void cargarDesdeCsv(String rutaArchivo) throws IOException {
        List<ContenidoAudiovisual> cargados = gestorArchivos.cargarDesdeCSV(rutaArchivo);
        contenidos.clear();
        contenidos.addAll(cargados);
    }
    //Guarda la lista actual de contenidos en memoria
    public void guardarEnCsv(String rutaArchivo) throws IOException {
        gestorArchivos.guardarEnCSV(rutaArchivo, contenidos);
    }
    //Lee contenidos desde un archivo TXT y los añade a la lista actual
    public void importarDesdeTxt(String rutaArchivo) throws IOException {
        List<ContenidoAudiovisual> importados = imprimirTxt.leerDesdeTxt(rutaArchivo);
        contenidos.addAll(importados);
    }
    //Genera y exporta un archivo TXT con la factura 
    public void exportarFacturaTxt(String rutaSalida) throws IOException {
        imprimirTxt.generarFacturaTxt(rutaSalida, contenidos);
    }
 
}