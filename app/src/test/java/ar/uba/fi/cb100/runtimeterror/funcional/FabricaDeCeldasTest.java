package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.runtimeterror.datos.Agua;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Lava;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Salida;
import org.junit.jupiter.api.Test;

class FabricaDeCeldasTest {
    @Test
    void creaLasCeldasDeCadaSimboloUsandoLosCostosConfigurados() {
        FabricaDeCeldas fabrica = new FabricaDeCeldas(new Costos(2, 4, 9));

        assertEquals(2, assertInstanceOf(Pared.class, fabrica.crear('#')).getCosto());
        assertEquals(2, assertInstanceOf(Piso.class, fabrica.crear('.')).getCosto());
        assertEquals(2, assertInstanceOf(Piso.class, fabrica.crear('E')).getCosto());
        assertEquals(2, assertInstanceOf(Piso.class, fabrica.crear('C')).getCosto());
        assertEquals(2, assertInstanceOf(Piso.class, fabrica.crear('M')).getCosto());
        assertEquals(4, assertInstanceOf(Agua.class, fabrica.crear('~')).getCosto());
        assertEquals(9, assertInstanceOf(Lava.class, fabrica.crear('^')).getCosto());
        assertEquals(2, assertInstanceOf(Salida.class, fabrica.crear('S')).getCosto());
    }

    @Test
    void rechazaCostosNulosYSimbolosNoReconocidos() {
        assertThrows(IllegalArgumentException.class, () -> new FabricaDeCeldas(null));

        FabricaDeCeldas fabrica = new FabricaDeCeldas(new Costos(1, 3, 8));
        assertThrows(IllegalArgumentException.class, () -> fabrica.crear('?'));
        assertThrows(IllegalArgumentException.class, () -> fabrica.crear(' '));
    }
}
