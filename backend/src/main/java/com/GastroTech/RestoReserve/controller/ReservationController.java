public class ReservationController {
    @RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor // Genera el constructor para la inyección de dependencias (Lombok)
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    public ResponseEntity<ReservationResponseDTO> create(@Valid @RequestBody ReservationRequestDTO dto) {
        // Obtenemos el usuario del contexto de seguridad (JWT)
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        
        ReservationResponseDTO response = reservationService.saveReservation(dto, currentUsername);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
}
