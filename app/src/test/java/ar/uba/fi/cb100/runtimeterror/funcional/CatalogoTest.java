package ar.uba.fi.cb100.runtimeterror.funcional;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogoTest {

    @Test
    void creaCadaTipoConLaFabricaRegistradaParaSuNombre() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("PUNTOS", () -> "contenido de puntos");
        catalogo.registrar("TRAMPA", () -> "contenido de trampa");

        assertEquals("contenido de puntos", catalogo.crear("PUNTOS"));
        assertEquals("contenido de trampa", catalogo.crear("TRAMPA"));
    }

    @Test
    void registrarNoEjecutaLaFabrica() {
        Catalogo<Integer> catalogo = new Catalogo<>();
        int[] creaciones = {0};
        Fabrica<Integer> fabrica = () -> ++creaciones[0];

        catalogo.registrar("CONTADOR", fabrica);

        assertEquals(0, creaciones[0]);
        assertEquals(1, catalogo.crear("CONTADOR"));
        assertEquals(1, creaciones[0]);
    }

    @Test
    void crearInvocaLaFabricaCadaVezSinCompartirEjemplares() {
        Catalogo<List<String>> catalogo = new Catalogo<>();
        catalogo.registrar("LISTA", ArrayList::new);
        List<String> primero = catalogo.crear("LISTA");
        primero.add("dato del primer ejemplar");

        List<String> segundo = catalogo.crear("LISTA");

        assertNotSame(primero, segundo);
        assertTrue(segundo.isEmpty());
    }

    @Test
    void rechazaCrearUnNombreNoRegistrado() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("PUNTOS", () -> "puntos");

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crear("DESCONOCIDO"));
        assertEquals("puntos", catalogo.crear("PUNTOS"));
    }

    @Test
    void registrarRechazaNombresNulosOVacios() {
        Catalogo<String> catalogo = new Catalogo<>();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.registrar(null, () -> "valor"));
        for (String nombre : List.of("", " ", "\t", "\n")) {
            assertThrows(IllegalArgumentException.class,
                    () -> catalogo.registrar(nombre, () -> "valor"));
        }
        assertThrows(IllegalStateException.class,
                () -> catalogo.sortear(new Random(1)));
    }

    @Test
    void crearRechazaNombresNulosOVacios() {
        Catalogo<String> catalogo = new Catalogo<>();

        assertThrows(IllegalArgumentException.class, () -> catalogo.crear(null));
        for (String nombre : List.of("", " ", "\t", "\n")) {
            assertThrows(IllegalArgumentException.class, () -> catalogo.crear(nombre));
        }
    }

    @Test
    void rechazaUnaFabricaNulaSinReservarElNombre() {
        Catalogo<String> catalogo = new Catalogo<>();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.registrar("PUNTOS", null));
        catalogo.registrar("PUNTOS", () -> "puntos");

        assertEquals("puntos", catalogo.crear("PUNTOS"));
        assertEquals("puntos", catalogo.sortear(randomQueElige(0, 1)));
    }

    @Test
    void rechazaNombresRepetidosSinReemplazarLaFabricaNiDuplicarElSorteo() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("PUNTOS", () -> "original");

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.registrar("PUNTOS", () -> "reemplazo"));

        assertEquals("original", catalogo.crear("PUNTOS"));
        assertEquals("original", catalogo.sortear(randomQueElige(0, 1)));
    }

    @Test
    void losNombresDistinguenMayusculasYMinusculas() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("PUNTOS", () -> "mayusculas");
        catalogo.registrar("puntos", () -> "minusculas");

        assertEquals("mayusculas", catalogo.crear("PUNTOS"));
        assertEquals("minusculas", catalogo.crear("puntos"));
    }

    @Test
    void cadaCatalogoMantieneSusPropiosRegistros() {
        Catalogo<String> contenidos = new Catalogo<>();
        Catalogo<Integer> cantidades = new Catalogo<>();
        contenidos.registrar("TIPO", () -> "contenido");
        cantidades.registrar("TIPO", () -> 100);

        assertEquals("contenido", contenidos.crear("TIPO"));
        assertEquals(100, cantidades.crear("TIPO"));
    }

    @Test
    void sortearRechazaUnCatalogoVacio() {
        Catalogo<String> catalogo = new Catalogo<>();

        assertThrows(IllegalStateException.class,
                () -> catalogo.sortear(new Random(1)));
    }

    @Test
    void sortearRechazaUnRandomNulo() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("PUNTOS", () -> "puntos");

        assertThrows(IllegalArgumentException.class, () -> catalogo.sortear(null));
    }

    @Test
    void sortearUsaElRandomRecibidoYElOrdenDeRegistro() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("Z", () -> "primero");
        catalogo.registrar("A", () -> "segundo");
        catalogo.registrar("M", () -> "tercero");

        assertEquals("primero", catalogo.sortear(randomQueElige(0, 3)));
        assertEquals("segundo", catalogo.sortear(randomQueElige(1, 3)));
        assertEquals("tercero", catalogo.sortear(randomQueElige(2, 3)));
    }

    @Test
    void sortearInvocaLaFabricaEnCadaSorteoYNoAgotaElCatalogo() {
        Catalogo<List<String>> catalogo = new Catalogo<>();
        catalogo.registrar("LISTA", ArrayList::new);
        List<String> primero = catalogo.sortear(randomQueElige(0, 1));
        primero.add("dato del primer ejemplar");

        List<String> segundo = catalogo.sortear(randomQueElige(0, 1));

        assertNotSame(primero, segundo);
        assertTrue(segundo.isEmpty());
    }

    @Test
    void mismaSemillaYOrdenDeRegistroReproducenLaSecuencia() {
        Catalogo<String> primero = new Catalogo<>();
        Catalogo<String> segundo = new Catalogo<>();
        for (String nombre : List.of("Z", "A", "M")) {
            primero.registrar(nombre, () -> nombre);
            segundo.registrar(nombre, () -> nombre);
        }
        Random randomPrimero = new Random(1234);
        Random randomSegundo = new Random(1234);

        for (int i = 0; i < 30; i++) {
            assertEquals(primero.sortear(randomPrimero), segundo.sortear(randomSegundo));
        }
    }

    @Test
    void crearRechazaUnResultadoNuloDeLaFabrica() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("INVALIDO", () -> null);

        assertThrows(IllegalStateException.class, () -> catalogo.crear("INVALIDO"));
    }

    @Test
    void sortearRechazaUnResultadoNuloDeLaFabrica() {
        Catalogo<String> catalogo = new Catalogo<>();
        catalogo.registrar("INVALIDO", () -> null);

        assertThrows(IllegalStateException.class,
                () -> catalogo.sortear(randomQueElige(0, 1)));
    }

    @Test
    void propagaElErrorDeLaFabricaSinReemplazarlo() {
        Catalogo<String> catalogo = new Catalogo<>();
        IllegalStateException errorDeFabrica = new IllegalStateException("Fallo al crear");
        catalogo.registrar("FALLA", () -> {
            throw errorDeFabrica;
        });

        assertSame(errorDeFabrica,
                assertThrows(IllegalStateException.class, () -> catalogo.crear("FALLA")));
    }

    private Random randomQueElige(int indice, int cantidadEsperada) {
        return new Random(0) {
            @Override
            public int nextInt(int limite) {
                assertEquals(cantidadEsperada, limite);
                return indice;
            }
        };
    }
}
