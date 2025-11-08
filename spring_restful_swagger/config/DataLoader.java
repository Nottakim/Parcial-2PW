package co.edu.usco.pw.spring_restful_swagger.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Set;

import co.edu.usco.pw.spring_restful_swagger.repository.RolRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.UsuarioRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.TipoVehiculoRepository;
import co.edu.usco.pw.spring_restful_swagger.repository.ParqueaderoRepository;
import co.edu.usco.pw.spring_restful_swagger.model.Rol;
import co.edu.usco.pw.spring_restful_swagger.model.Usuario;
import co.edu.usco.pw.spring_restful_swagger.model.TipoVehiculo;
import co.edu.usco.pw.spring_restful_swagger.model.Parqueadero;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TipoVehiculoRepository tipoVehiculoRepository;

    @Autowired
    private ParqueaderoRepository parqueaderoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        logger.debug("DataLoader: comprobando roles y usuarios");

        // Crear/obtener rol Administrador (antes ROLE_ADMIN)
        Rol adminRole = rolRepository.findByNombre("ROLE_ADMINISTRADOR").orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("ROLE_ADMINISTRADOR");
            return rolRepository.save(r);
        });

        // Crear/obtener rol Cliente (antes ROLE_USER)
        Rol clienteRole = rolRepository.findByNombre("ROLE_CLIENTE").orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("ROLE_CLIENTE");
            return rolRepository.save(r);
        });

        // Crear/obtener rol Acomodador (nuevo)
        Rol acomodadorRole = rolRepository.findByNombre("ROLE_ACOMODADOR").orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("ROLE_ACOMODADOR");
            return rolRepository.save(r);
        });

        // Administrador (usuario con roles administrador + cliente)
        String adminUsername = "admin";
        String adminEmail = "admin@example.com";
        String adminRawPassword = "admin123";

        Usuario admin = usuarioRepository.findByUsername(adminUsername).orElse(null);
        if (admin == null) {
            admin = new Usuario();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminRawPassword));
            admin.setRoles(Set.of(adminRole, clienteRole));
            usuarioRepository.save(admin);
            logger.info("Usuario admin creado: {} (email: {})", admin.getUsername(), admin.getEmail());
        } else {
            boolean needsUpdate = admin.getEmail() == null || admin.getEmail().isBlank() || !isBcrypt(admin.getPassword());
            if (needsUpdate) {
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminRawPassword));
                admin.setRoles(Set.of(adminRole, clienteRole));
                usuarioRepository.save(admin);
                logger.info("Usuario admin existente actualizado (email/password) para permitir login con admin/admin123");
            } else {
                logger.debug("Usuario admin existente y con password BCrypt: {}", admin.getUsername());
            }
        }

        // Cliente (usuario normal)
        String userUsername = "user";
        String userEmail = "user@example.com";
        String userRawPassword = "user123";

        Usuario user = usuarioRepository.findByUsername(userUsername).orElse(null);
        if (user == null) {
            user = new Usuario();
            user.setUsername(userUsername);
            user.setEmail(userEmail);
            user.setPassword(passwordEncoder.encode(userRawPassword));
            user.setRoles(Set.of(clienteRole));
            usuarioRepository.save(user);
            logger.info("Usuario normal creado: {} (email: {})", user.getUsername(), user.getEmail());
        } else {
            boolean needsUpdate = user.getEmail() == null || user.getEmail().isBlank() || !isBcrypt(user.getPassword());
            if (needsUpdate) {
                user.setEmail(userEmail);
                user.setPassword(passwordEncoder.encode(userRawPassword));
                user.setRoles(Set.of(clienteRole));
                usuarioRepository.save(user);
                logger.info("Usuario normal existente actualizado (email/password) para permitir login con user/user123");
            } else {
                logger.debug("Usuario normal existente y con password BCrypt: {}", user.getUsername());
            }
        }

        // Nuevo usuario: acomodador
        String acomodadorUsername = "acomodador";
        String acomodadorEmail = "acomodador@example.com";
        String acomodadorRawPassword = "acomodador123";

        Usuario acomodador = usuarioRepository.findByUsername(acomodadorUsername).orElse(null);
        if (acomodador == null) {
            acomodador = new Usuario();
            acomodador.setUsername(acomodadorUsername);
            acomodador.setEmail(acomodadorEmail);
            acomodador.setPassword(passwordEncoder.encode(acomodadorRawPassword));
            // Asignamos el rol propio de acomodador. Si prefieres que tenga otro rol, puedes cambiar esto.
            acomodador.setRoles(Set.of(acomodadorRole));
            usuarioRepository.save(acomodador);
            logger.info("Usuario acomodador creado: {} (email: {})", acomodador.getUsername(), acomodador.getEmail());
        } else {
            boolean needsUpdate = acomodador.getEmail() == null || acomodador.getEmail().isBlank() || !isBcrypt(acomodador.getPassword());
            if (needsUpdate) {
                acomodador.setEmail(acomodadorEmail);
                acomodador.setPassword(passwordEncoder.encode(acomodadorRawPassword));
                acomodador.setRoles(Set.of(acomodadorRole));
                usuarioRepository.save(acomodador);
                logger.info("Usuario acomodador existente actualizado (email/password)");
            } else {
                logger.debug("Usuario acomodador existente y con password BCrypt: {}", acomodador.getUsername());
            }
        }

      
      
    }

    

    
    private boolean isBcrypt(String password) {
        if (password == null) return false;
        return password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
    }
}