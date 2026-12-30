package memoria;

import clientes.Cliente;
import clientes.ClienteEmpresa;
import clientes.ClienteParticular;
import envios.Dimensiones;
import envios.Envio;
import envios.EnvioEstandar;
import envios.EnvioFragil;
import envios.EnvioInternacional;
import envios.EnvioRefrigerado;
import envios.EnvioUrgente;
import reparto.Repartidor;
import reparto.Ruta;
import vehiculos.Camion;
import vehiculos.Furgoneta;
import vehiculos.FurgonetaRefrigerada;
import vehiculos.Moto;
import vehiculos.Vehiculo;

public class BaseDatosDemo {
        // Esta clase hace de base de datos temporal para comodidad de la tarea
        // Permite precargar un conjunto base de:
        // - Clientes,
        // - Vehiculos,
        // - Repartidores,
        // - Envios de todo tipo
        // Las rutas comienzan vacias para probar la planificacion diaria

        private final Repositorio<Cliente> clientes;
        private final Repositorio<Vehiculo> vehiculos;
        private final Repositorio<Repartidor> repartidores;
        private final Repositorio<Envio> envios;
        private final Repositorio<Ruta> rutas;

        public BaseDatosDemo() {
                // Sobrecarga que llama a cargarDatosDemo con true para precargar datos de
                // ejemplo
                this(true);
        }

        public BaseDatosDemo(boolean cargarDemo) {
                // Crea los repositorios de cada tipo
                // Lambdas extractorId:
                // Cliente::getId equivale a cliente -> cliente.getId(), etc
                this.clientes = new RepositorioMemoria<>("Cliente", Cliente::getId);
                this.vehiculos = new RepositorioMemoria<>("Vehiculo", Vehiculo::getId);
                this.repartidores = new RepositorioMemoria<>("Repartidor", Repartidor::getId);
                this.envios = new RepositorioMemoria<>("Envio", Envio::getId);
                this.rutas = new RepositorioMemoria<>("Ruta", Ruta::getId);

                if (cargarDemo) {
                        cargarDatosDemo();
                }
        }

        public Repositorio<Cliente> getClientes() {
                return clientes;
        }

        public Repositorio<Vehiculo> getVehiculos() {
                return vehiculos;
        }

        public Repositorio<Repartidor> getRepartidores() {
                return repartidores;
        }

        public Repositorio<Envio> getEnvios() {
                return envios;
        }

        public Repositorio<Ruta> getRutas() {
                return rutas;
        }

        public final void cargarDatosDemo() {
                // Precarga un conjunto base de clientes, vehiculos, repartidores y envios de
                // todos los tipos
                // Util para pruebas rapidas
                ClienteParticular particular1 = new ClienteParticular(
                                "12345678Z", "Alex Campos", "alex.campos@gmail.com");
                ClienteParticular particular2 = new ClienteParticular(
                                "87654321X", "Carlos Mendez", "carlos.mendez@uemc.es");
                ClienteEmpresa empresa1 = new ClienteEmpresa(
                                "B12345678", "Bonilla a la Vista SL", "hola@bonilla.es");
                ClienteEmpresa empresa2 = new ClienteEmpresa(
                                "A87654321", "Croqueta y Presumida SA", "hola.croqueta@presumida.es");

                clientes.guardar(particular1);
                clientes.guardar(particular2);
                clientes.guardar(empresa1);
                clientes.guardar(empresa2);

                Vehiculo moto = new Moto("1234BCD");
                Vehiculo furgoneta = new Furgoneta("2345FGH");
                Vehiculo furgonetaRefrigerada = new FurgonetaRefrigerada("3456JKL");
                Vehiculo camion = new Camion("4567MNP");

                vehiculos.guardar(moto);
                vehiculos.guardar(furgoneta);
                vehiculos.guardar(furgonetaRefrigerada);
                vehiculos.guardar(camion);

                repartidores.guardar(new Repartidor("11825394B", "Bill Gates", moto, 4));
                repartidores.guardar(new Repartidor("82334752C", "Elon Musk", furgoneta, 3));
                repartidores.guardar(new Repartidor("63435569D", "Jensen Huang", furgonetaRefrigerada, 3));
                repartidores.guardar(new Repartidor("44136665F", "Sam Altman", camion, 5));

                envios.guardar(new EnvioEstandar(
                                particular1, 0.3, new Dimensiones(30, 22, 2),
                                "A Coruna", "Calle Real 14, A Coruna"));
                envios.guardar(new EnvioEstandar(
                                empresa1, 18.0, new Dimensiones(110, 60, 50),
                                "Poligono de Sabon, Arteixo, A Coruna", "Mercado Plaza de Lugo, A Coruna"));
                envios.guardar(new EnvioUrgente(
                                particular2, 3.5, new Dimensiones(35, 25, 20),
                                "A Coruna", "Avenida de Linares Rivas 42, A Coruna"));
                envios.guardar(new EnvioInternacional(
                                empresa1, 8.0, new Dimensiones(45, 35, 30),
                                "Poligono de Sabon, Arteixo, A Coruna", "Rue de Rivoli 20, Paris", "Francia", 450.0));
                envios.guardar(new EnvioFragil(
                                particular1, 4.0, new Dimensiones(40, 30, 25),
                                "A Coruna", "Canton Grande 24, A Coruna", 300.0, true));
                envios.guardar(new EnvioRefrigerado(
                                empresa2, 10.0, new Dimensiones(50, 40, 35),
                                "Obrador Croqueta y Presumida, Poligono de Pocomaco, A Coruna",
                                "Tienda Calle Real 35, A Coruna", 4.0, 600.0));
                envios.guardar(new EnvioRefrigerado(
                                empresa2, 6.0, new Dimensiones(40, 35, 30),
                                "Obrador Croqueta y Presumida, Poligono de Pocomaco, A Coruna",
                                "Restaurante Avenida de la Marina 18, A Coruna", -18.0, 350.0));
        }

        public String generarResumen() {
                return "Base de datos demo cargada -> "
                                + "Clientes: " + clientes.contar()
                                + " > Vehiculos: " + vehiculos.contar()
                                + " > Repartidores: " + repartidores.contar()
                                + " > Envios: " + envios.contar()
                                + " > Rutas: " + rutas.contar();
        }
}
