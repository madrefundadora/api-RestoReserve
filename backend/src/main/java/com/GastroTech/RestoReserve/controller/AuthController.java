@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authManager;
    private final UserDetailsService servicioUsuario;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authManager,
                          UserDetailsService servicioUsuario,
                          JwtUtil jwtUtil,
                          UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder) {
        this.authManager = authManager;
        this.servicioUsuario = servicioUsuario;
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Endpoint inicio sesion 
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getContrasena()));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(AuthResponse.error("Email o contraseña incorrectos. Intenta de nuevo."));
        }

        UserDetails userDetails = servicioUsuario.loadUserByUsername(req.getEmail());
        Usuario usuario = usuarioRepository.findByEmail(req.getEmail()).orElseThrow();
        String token = jwtUtil.generateToken(userDetails, usuario.getRol());

        return ResponseEntity.ok(new AuthResponse(
                token,
                usuario.getEmail(),
                usuario.getNombre(),
                usuario.getRol()));
    }

    // endpoint nuevo usuario 
    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegisterRequest req) {

        if (usuarioRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(AuthResponse.error("Ya existe una cuenta registrada con ese email, intentalo de nuevo. "));
        }

        String rol = "alumno"; // sale por defecto

        Usuario nuevo = new Usuario();
        nuevo.setNombre(req.getNombre());
        nuevo.setEmail(req.getEmail());
        nuevo.setContrasena(passwordEncoder.encode(req.getContrasena()));
        nuevo.setRol(rol);
        nuevo.setActivo(true);
        nuevo.setSaldo(0.0);

        usuarioRepository.save(nuevo);

        UserDetails userDetails = servicioUsuario.loadUserByUsername(nuevo.getEmail());
        String token = jwtUtil.generateToken(userDetails, rol);

        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(
                token,
                nuevo.getEmail(),
                nuevo.getNombre(),
                nuevo.getRol()));
    }
}