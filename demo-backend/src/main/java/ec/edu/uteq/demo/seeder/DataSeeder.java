package ec.edu.uteq.demo.seeder;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ec.edu.uteq.demo.producto.Producto;
import ec.edu.uteq.demo.producto.ProductoRepository;
import ec.edu.uteq.demo.usuario.Usuario;
import ec.edu.uteq.demo.usuario.UsuarioRepository;

@Component
public class DataSeeder implements CommandLineRunner {

	private final ProductoRepository productoRepository;
	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public DataSeeder(ProductoRepository productoRepository, UsuarioRepository usuarioRepository,
			PasswordEncoder passwordEncoder) {
		this.productoRepository = productoRepository;
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		if (usuarioRepository.count() == 0) {
			usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin123")));
		}
		if (productoRepository.count() == 0) {
			productoRepository.saveAll(List.of(
					new Producto("Laptop", "Computación", new BigDecimal("1299.99"), 10),
					new Producto("Mouse", "Computación", new BigDecimal("19.90"), 50),
					new Producto("Teclado", "Computación", new BigDecimal("49.90"), 30)));
		}
	}
}
