package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utilidad para leer los archivos de entrada/configuración usados por los
 * simuladores desde la interfaz gráfica.
 *
 * Formato esperado para la cadena de referencias (reemplazo de páginas):
 *   Una línea con números separados por comas o espacios. Ej: 1,2,3,4,1,2,5,1,2,3,4,5
 *
 * Formato esperado para la configuración de traducción de direcciones:
 *   pares clave=valor, uno por línea. Ej:
 *     memoriaVirtual=1024
 *     tamanoPagina=64
 *     numMarcos=8
 *     direcciones=10,70,200,1000
 */
public class LectorArchivo {

    public static List<Integer> leerReferencias(String rutaArchivo) throws IOException {
        List<String> lineas = Files.readAllLines(Path.of(rutaArchivo));
        StringBuilder contenido = new StringBuilder();
        for (String linea : lineas) {
            String limpia = linea.trim();
            if (limpia.isEmpty() || limpia.startsWith("#")) continue; // ignora comentarios y lineas vacias
            int idxComentario = limpia.indexOf('#');
            if (idxComentario >= 0) {
                limpia = limpia.substring(0, idxComentario).trim(); // recorta comentario al final de la linea
            }
            if (!limpia.isEmpty()) {
                contenido.append(limpia).append(" ");
            }
        }
        return parsearListaEnteros(contenido.toString());
    }

    public static List<Integer> parsearListaEnteros(String contenido) {
        List<Integer> numeros = new ArrayList<>();
        String[] partes = contenido.split("[,\\s]+");
        for (String parte : partes) {
            if (!parte.isBlank()) {
                numeros.add(Integer.parseInt(parte.trim()));
            }
        }
        return numeros;
    }

    public static Map<String, String> leerConfiguracion(String rutaArchivo) throws IOException {
        Map<String, String> config = new LinkedHashMap<>();
        List<String> lineas = Files.readAllLines(Path.of(rutaArchivo));
        for (String linea : lineas) {
            linea = linea.trim();
            if (linea.isEmpty() || linea.startsWith("#")) continue;
            int idx = linea.indexOf('=');
            if (idx > 0) {
                String clave = linea.substring(0, idx).trim();
                String valor = linea.substring(idx + 1).trim();
                config.put(clave, valor);
            }
        }
        return config;
    }
}
