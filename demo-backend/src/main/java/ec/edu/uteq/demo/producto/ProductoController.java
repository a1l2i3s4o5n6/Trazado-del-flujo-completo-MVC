package ec.edu.uteq.demo.producto;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

	private final ProductoService productoService;

	public ProductoController(ProductoService productoService) {
		this.productoService = productoService;
	}

	@GetMapping
	public ResponseEntity<List<Producto>> listarTodos() {
		return ResponseEntity.ok(productoService.listarTodos());
	}

	@PostMapping
	public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(producto));
	}
}
