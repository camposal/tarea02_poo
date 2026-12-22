package envios;

public interface Asegurable {
    // Permite tratar distintos tipos de envíos de forma uniforme (polimorfismo)

    // Obtiene el costo declarado del objeto que se va a asegurar
    double getValorDeclarado();

    // Obtiene la tarifa calculada para asegurar el envío
    double calcularPrimaSeguro();
}
