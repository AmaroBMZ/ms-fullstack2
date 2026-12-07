package sg.ordenes_service;



import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import sg.ordenes_service.model.Encomienda;
import sg.ordenes_service.model.EstadoEncomienda;
import sg.ordenes_service.repository.EncomiendaRepository;
import sg.ordenes_service.service.EncomiendaService;
/**
 * Pruebas unitarias de ordenes que comprueban reglas de negocio con dependencias simuladas.
 */

@ExtendWith(MockitoExtension.class)
class EncomiendaServiceTest {
    @Mock private EncomiendaRepository repository;
    @InjectMocks private EncomiendaService service;

    @Test
    void crearGeneraCodigoEstadoYFechas() {
        Encomienda nueva = encomienda();
        when(repository.existsByCodigoSeguimiento(any())).thenReturn(false);
        when(repository.save(any(Encomienda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Encomienda guardada = service.crear(nueva);

        assertTrue(guardada.getCodigoSeguimiento().matches("DINO-[A-F0-9]{8}"));
        assertEquals(EstadoEncomienda.EN_RECEPCION, guardada.getEstado());
        assertNotNull(guardada.getFechaCreacion());
        assertNotNull(guardada.getFechaActualizacion());
    }

    @Test
    void crearRechazaCuerpoNulo() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.crear(null));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(repository);
    }

    @Test
    void buscarPorCodigoNormalizaMayusculas() {
        Encomienda existente = encomienda();
        when(repository.findByCodigoSeguimiento("DINO-ABCD1234")).thenReturn(Optional.of(existente));

        assertSame(existente, service.porCodigo("dino-abcd1234"));
    }

    @Test
    void listaHistorialPorCorreoSinAlterarElFiltro() {
        service.porCorreoCliente("persona@example.com");
        verify(repository).findByCorreoClienteIgnoreCaseOrderByFechaCreacionDesc("persona@example.com");
    }
    // Verifica el caso «encomienda».

    private Encomienda encomienda() {
        Encomienda e = new Encomienda();
        e.setNombreCliente("Persona Prueba");
        e.setCorreoCliente("persona@example.com");
        e.setDireccionEnvio("Calle 1");
        e.setDetallePedido("{\"items\":[]}");
        e.setTotal(new BigDecimal("1000"));
        return e;
    }
}
