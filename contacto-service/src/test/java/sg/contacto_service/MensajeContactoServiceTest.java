package sg.contacto_service;



import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import sg.contacto_service.model.EstadoContacto;
import sg.contacto_service.model.MensajeContacto;
import sg.contacto_service.repository.MensajeContactoRepository;
import sg.contacto_service.service.MensajeContactoService;
/**
 * Pruebas unitarias de contacto que comprueban reglas de negocio con dependencias simuladas.
 */

@ExtendWith(MockitoExtension.class)
class MensajeContactoServiceTest {
    @Mock private MensajeContactoRepository repository;
    @InjectMocks private MensajeContactoService service;

    @Test
    void crearGuardaMensaje() {
        MensajeContacto nuevo = mensaje();
        when(repository.save(nuevo)).thenReturn(nuevo);
        assertSame(nuevo, service.crear(nuevo));
        verify(repository).save(nuevo);
    }

    @Test
    void crearRechazaCuerpoNulo() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.crear(null));
        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(repository);
    }

    @Test
    void actualizarCambiaSoloLosCamposRecibidos() {
        MensajeContacto existente = mensaje();
        existente.setEstado(EstadoContacto.NUEVO);
        MensajeContacto cambio = new MensajeContacto();
        cambio.setEstado(EstadoContacto.EN_REVISION);
        when(repository.findById(7L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        MensajeContacto actualizado = service.actualizar(7L, cambio);

        assertEquals(EstadoContacto.EN_REVISION, actualizado.getEstado());
        assertEquals("¿Hay stock?", actualizado.getMensaje());
    }

    @Test
    void actualizarInexistenteResponde404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.actualizar(99L, new MensajeContacto()));
        assertEquals(404, error.getStatusCode().value());
        verify(repository, never()).save(any());
    }
    // Verifica el caso «mensaje».

    private MensajeContacto mensaje() {
        MensajeContacto m = new MensajeContacto();
        m.setNombre("Persona");
        m.setCorreo("persona@example.com");
        m.setAsunto("Consulta");
        m.setMensaje("¿Hay stock?");
        return m;
    }
}
