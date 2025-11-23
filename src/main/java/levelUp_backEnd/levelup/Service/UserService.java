package levelUp_backEnd.levelup.Service;

import levelUp_backEnd.levelup.Model.User;
import levelUp_backEnd.levelup.Repository.UserRepository;
import levelUp_backEnd.levelup.Dto.Dtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public User register(String name, String email, String password, String role, String address, String phone) {
        if (!hasText(name) || !hasText(email) || !hasText(password) || !hasText(address) || !hasText(phone)) {
            throw new IllegalArgumentException("Todos los campos son obligatorios");
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (repo.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email ya registrado");
        }

        User u = new User(name.trim(), normalizedEmail, password);
        String r = (role != null ? role.trim().toUpperCase(Locale.ROOT) : "VENTAS");
        if (!java.util.Set.of("ADMIN", "BODEGUERO", "VENTAS").contains(r)) {
            r = "VENTAS";
        }
        u.setRole(r);
        u.setAddress(address.trim());
        u.setPhone(phone.trim());
        return repo.save(u);
    }

    @Transactional(readOnly = true)
    public User authenticate(String email, String password) {
        if (!hasText(email) || !hasText(password)) {
            throw new IllegalArgumentException("Email y contraseña son obligatorios");
        }
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return repo.findByEmail(normalizedEmail)
                .filter(u -> Objects.equals(u.getPassword(), password))
                .orElseThrow(() -> new IllegalArgumentException("Credenciales inválidas"));
    }

    @Transactional
    public User update(Long id, Dtos.UpdateProfileRequest req) {
        User u = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        if (req == null) throw new IllegalArgumentException("Request de actualización vacío");

        if (req.name != null && hasText(req.name)) u.setName(req.name.trim());
        if (req.email != null && hasText(req.email)) {
            String normalizedEmail = req.email.trim().toLowerCase(java.util.Locale.ROOT);
            if (!normalizedEmail.equals(u.getEmail()) && repo.existsByEmail(normalizedEmail)) {
                throw new IllegalArgumentException("Email ya registrado");
            }
            u.setEmail(normalizedEmail);
        }
        if (req.address != null) u.setAddress(req.address.trim());
        if (req.phone != null) u.setPhone(req.phone.trim());
        if (req.role != null && hasText(req.role)) {
            String r = req.role.trim().toUpperCase(java.util.Locale.ROOT);
            if (!java.util.Set.of("ADMIN", "BODEGUERO", "VENTAS").contains(r)) {
                throw new IllegalArgumentException("Rol inválido");
            }
            u.setRole(r);
        }
        if (req.preferences != null) u.setPreferences(req.preferences);

        return repo.save(u);
    }

    @Transactional(readOnly = true)
    public User get(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public java.util.List<User> listAll() {
        return repo.findAll();
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("Usuario no encontrado: " + id);
        }
        repo.deleteById(id);
    }

    private boolean hasText(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
