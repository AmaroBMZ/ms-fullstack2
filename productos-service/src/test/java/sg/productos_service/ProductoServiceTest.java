package sg.productos_service;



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

import sg.productos_service.model.Producto;
import sg.productos_service.repository.ProductoRepository;
import sg.productos_service.service.ProductoService;
/**
 * Pruebas unitarias de productos que comprueban reglas de negocio con dependencias simuladas.
 */

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {
    @Mock private ProductoRepository repository;
    @InjectMocks private ProductoService service;

    @Test
    void crearRecortaCodigoYGuardaProducto() {
        Producto producto = producto();
        producto.setCodigo("  PAD-01  ");
        when(repository.existsByCodigo("PAD-01")).thenReturn(false);
        when(repository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Producto guardado = service.crear(producto);

        assertEquals("PAD-01", guardado.getCodigo());
        verify(repository).save(producto);
    }

    @Test
    void crearRechazaCodigoVacioAntesDeConsultarRepositorio() {
        Producto producto = producto();
        producto.setCodigo("  ");

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.crear(producto));

        assertEquals(400, error.getStatusCode().value());
        verifyNoInteractions(repository);
    }

    @Test
    void crearRechazaCodigoDuplicado() {
        Producto producto = producto();
        producto.setCodigo("PAD-01");
        when(repository.existsByCodigo("PAD-01")).thenReturn(true);

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> service.crear(producto));

        assertEquals(409, error.getStatusCode().value());
        verify(repository, never()).save(any());
    }

    @Test
    void actualizarPorCodigoSoloCambiaDatosRecibidos() {
        Producto existente = producto();
        existente.setCodigo("PAD-01");
        Producto cambio = new Producto();
        cambio.setNombre("Control nuevo");
        cambio.setStock(5);
        when(repository.findByCodigo("PAD-01")).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        Producto actualizado = service.actualizarPorCodigo("PAD-01", cambio);

        assertEquals("Control nuevo", actualizado.getNombre());
        assertEquals(5, actualizado.getStock());
        assertEquals("Accesorios", actualizado.getCategoria());
    }
    // Verifica el caso «producto».

    private Producto producto() {
        Producto producto = new Producto();
        producto.setCodigo("PAD-01");
        producto.setNombre("Control");
        producto.setCategoria("Accesorios");
        producto.setPrecio(new BigDecimal("50000"));
        producto.setStock(10);
        return producto;
    }
}
