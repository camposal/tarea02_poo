package memoria;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public interface Repositorio<T> {
    // Esta interface define el contrato: operaciones implementadas por repos
    // Genérico <T> para poder usarlo con cualquier tipo de entidad (asi no hay que
    // crear un repositorio por cada entidad)
    // Se utiliza en toda la aplicacion para guardar y consultar datos de forma
    // persistente

    void guardar(T entidad); // Guarda la entidad en el repositorio (si ya existe la reemplaza)

    Optional<T> buscarPorId(String id); // Busca el objeto, si no lo encuentra devuelve Optional.empty() (no null)

    T obtenerPorId(String id); // Busca y devuelve el objeto o lanza una excepcion si no existe

    boolean existe(String id);

    List<T> listarTodos(); // Devuelve todos los objetos del repositorio

    List<T> filtrar(Predicate<T> criterio); // Devuelve lista de objetos que cumplen el criterio (Predicate)

    boolean eliminar(String id);

    int contar(); // Devuelve la cantidad de objetos en el repositorio

    void limpiar(); // Limpia el repositorio borrando todos los datos
}
