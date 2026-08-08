package ec.edu.uteq.demo.producto;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {

	private final ProductoRepository productoRepository;

	public ProductoService(ProductoRepository productoRepository) {
		this.productoRepository = productoRepository;
	}

	@Transactional(readOnly = true)
	public List<Producto> listarTodos() {
		return productoRepository.findAll();
	}

	@Transactional
	public Producto crear(Producto producto) {
		return productoRepository.save(producto);
	}
}
