package utilidades;

public final class Validador {
    // Esta clase final no permite herencia 'extends'
    // El constructor privado no permite instanciar desde fuera y la excepción desde
    // adentro
    // Los métodos estáticos permiten ser llamados sin objeto

    private Validador() {
        throw new UnsupportedOperationException("Clase no destinada a instanciarse.");
    }

    public static String validarNif(String nif, boolean esEmpresa) {
        if (nif == null || nif.strip().isEmpty()) {
            throw new IllegalArgumentException("La identificacion no puede estar vacia.");
        }

        nif = nif.strip().toUpperCase();

        if (!esEmpresa) {
            // DNI: 8 dígitos + 1 letra
            if (!nif.matches("\\d{8}[A-HJ-NP-TV-Z]")) {
                throw new IllegalArgumentException("DNI invalido. Formato: 8Digitos|1Letra.");
            }
        } else {
            // NIF de empresa: 1 letra + 7 dígitos + 1 dígito/letra
            if (!nif.matches("[ABCDEFGHJKLMNPQRSUVW]\\d{7}[0-9A-Z]")) {
                throw new IllegalArgumentException("NIF invalido. Formato: 1Letra|7Digitos|1Digito/Letra.");
            }
        }

        return nif;
    }

    public static String validarString(String texto, boolean esEstricto) {
        if (texto == null || texto.strip().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }

        texto = texto.strip();
        // esEstricto = true --> ClienteParticular, descripciones
        // esEstricto = false --> ClienteEmpresa
        String regex = esEstricto ? "^[\\p{L}]+(\\s+[\\p{L}]+)*$" : "^[\\p{L}\\d]+(\\s+[\\p{L}\\d]+)*$";

        if (!texto.matches(regex)) {
            String detalle = esEstricto ? "letras y espacios." : "letras, numeros y espacios.";
            throw new IllegalArgumentException("El nombre solo puede contener " + detalle);
        }

        return texto.toUpperCase();
    }

    public static String validarCorreo(String correo) {
        // Formato aceptado: abc@dominio.ext sin espacios
        if (correo == null || correo.strip().isEmpty()) {
            throw new IllegalArgumentException("El correo no puede estar vacio.");
        }

        correo = correo.strip();
        if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")) {
            throw new IllegalArgumentException("El correo no tiene un formato valido.");
        }

        return correo.toLowerCase();
    }

    public static String validarTextoNoVacio(String texto, String campo) {
        if (texto == null || texto.strip().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacio.");
        }
        return texto.strip();
    }

    public static void validarPositivo(double valor, String campo) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
            throw new IllegalArgumentException("El valor de " + campo + " debe ser numerico y mayor que cero.");
        }
    }

    public static double validarDouble(double valor, String campo) {
        validarPositivo(valor, campo);
        return valor;
    }

    public static int validarEntero(int valor, String campo) {
        validarPositivo(valor, campo);
        return valor;
    }

    public static double validarRango(double valor, double min, double max, String campo) {
        // Comprueba que el valor (objetivo) esta dentro del rango [min, max] no
        // excluyentes
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < min || valor > max) {
            throw new IllegalArgumentException(
                    "El valor de " + campo + " debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static String validarMatricula(String matricula) {
        if (matricula == null || matricula.strip().isEmpty()) {
            throw new IllegalArgumentException("La matricula no puede estar vacia.");
        }

        // Normaliza espacios o guiones antes de comprobar el formato español (4 digitos
        // + 3 consonantes)
        String normalizada = matricula.strip().replaceAll("[\\s-]+", "").toUpperCase();
        if (!normalizada.matches("\\d{4}[BCDFGHJKLMNPRSTVWXYZ]{3}")) {
            throw new IllegalArgumentException(
                    "Matricula invalida. Formato esperado: 4 digitos y 3 consonantes (ej. 1234BCD).");
        }
        return normalizada;
    }

}
