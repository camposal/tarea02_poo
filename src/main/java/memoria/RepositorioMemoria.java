package memoria;

import excepciones.ExcepcionCorreos;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import utilidades.Validador;

public class RepositorioMemoria<T> implements Repositorio<T> {
    // Clase genérica que implementa Repositorio<T> para gestionar entidades
    // en memoria sin persistencia
    // Utiliza:
    // - LinkedHashMap para almacenar los datos,
    // - Function para extraer el ID de las entidades,
    // - Predicate para filtrar las entidades según criterio

    private final String nombreEntidad; // Util para mensajes de error y excepciones
    private final Function<T, String> extractorId; // Variable Function que recibe un obj T y devuelve su ID String
    private final Map<String, T> almacenamiento; // Diccionario clave-valor de ID-Obj T que respeta orden de inserción

    public RepositorioMemoria(String nombreEntidad, Function<T, String> extractorId) {
        if (extractorId == null) {
            throw new IllegalArgumentException("El extractor de ID no puede ser nulo.");
        }
        this.nombreEntidad = Validador.validarTextoNoVacio(nombreEntidad, "nombre de entidad");
        this.extractorId = extractorId; // Almacena lambda que extrae ID de un objeto T
        this.almacenamiento = new LinkedHashMap<>();
    }

    @Override
    public void guardar(T entidad) {
        if (entidad == null) {
            throw new IllegalArgumentException("No se puede guardar un registro nulo en " + nombreEntidad + ".");
        }
        String id = normalizarId(extractorId.apply(entidad)); // Utiliza lambda para obtener ID
        if (almacenamiento.containsKey(id)) {
            throw new ExcepcionCorreos(
                    "Ya existe un registro de " + nombreEntidad + " con el ID '" + id + "'.");
        }
        almacenamiento.put(id, entidad);
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        // Si no existe devuelve un Optional vacio
        if (id == null || id.strip().isEmpty()) {
            return Optional.empty();
        }
        // Si existe devuelve un Optional con el valor y si no null wrapped en Optional
        return Optional.ofNullable(almacenamiento.get(normalizarId(id)));
    }

    @Override
    public T obtenerPorId(String id) {
        String idNormalizado = normalizarId(id);
        T encontrado = almacenamiento.get(idNormalizado);
        if (encontrado == null) {
            throw new ExcepcionCorreos(
                    "No se encontro ningun registro de " + nombreEntidad + " con ID '" + idNormalizado + "'.");
        }
        return encontrado;
    }

    @Override
    public boolean existe(String id) {
        if (id == null || id.strip().isEmpty()) {
            return false;
        }
        return almacenamiento.containsKey(normalizarId(id));
    }

    @Override
    public List<T> listarTodos() {
        // Read only
        return List.copyOf(almacenamiento.values());
    }

    @Override
    public List<T> filtrar(Predicate<T> criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException("El criterio de filtrado no puede ser nulo.");
        }
        List<T> resultados = new ArrayList<>();
        // Itera sobre los valores y aplica el criterio
        for (T entidad : almacenamiento.values()) {
            if (criterio.test(entidad)) {
                resultados.add(entidad);
            }
        }
        return Collections.unmodifiableList(resultados);
    }

    @Override
    public boolean eliminar(String id) {
        if (id == null || id.strip().isEmpty()) {
            return false;
        }
        return almacenamiento.remove(normalizarId(id)) != null;
    }

    @Override
    public int contar() {
        return almacenamiento.size();
    }

    @Override
    public void limpiar() {
        almacenamiento.clear();
    }

    private String normalizarId(String id) {
        // Normaliza la clave para que las busquedas por ID no dependan de espacios ni
        // mayus
        return Validador.validarTextoNoVacio(id, "ID de " + nombreEntidad).toUpperCase();
    }
}
