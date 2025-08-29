package ch.teko.onlineshopbackend.web.rest;


import ch.teko.onlineshopbackend.domain.User;
import ch.teko.onlineshopbackend.repository.UserRepository;
import ch.teko.onlineshopbackend.security.JwtUtil;
import ch.teko.onlineshopbackend.service.dto.AuthResponse;
import ch.teko.onlineshopbackend.service.dto.LoginRequest;
import ch.teko.onlineshopbackend.service.dto.RegisterRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public AuthController(UserRepository u, PasswordEncoder e, JwtUtil j){
        this.userRepository =u; this.encoder=e; this.jwt=j;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req){
        if (req.getEmail()==null || req.getPassword()==null)
            return ResponseEntity.badRequest().build();
        if (userRepository.existsByEmail(req.getEmail()))
            return ResponseEntity.status(HttpStatus.CONFLICT).body("E-Mail bereits vergeben");
        var u = new User();
        u.setEmail(req.getEmail());
        u.setPassword(encoder.encode(req.getPassword()));
        u.setFullName(req.getFullName());
        u.setAddress(req.getAddress());
        userRepository.save(u);
        String token = jwt.generateToken(u.getEmail());
        long expires = 60L*60L*2L;
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, expires));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req){
        var u = userRepository.findByEmail(req.getEmail()).orElse(null);
        if (u==null || !encoder.matches(req.getPassword(), u.getPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        String token = jwt.generateToken(u.getEmail());
        long expires = 60L*60L*2L;
        return ResponseEntity.ok(new AuthResponse(token, expires));
    }
}

