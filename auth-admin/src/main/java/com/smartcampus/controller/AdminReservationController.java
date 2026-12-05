package com.smartcampus.controller;
import com.smartcampus.dto.ReservationDtos.*;
import com.smartcampus.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/admin")
public class AdminReservationController {
 private final ReservationService service;
 public AdminReservationController(ReservationService service){this.service=service;}
 @GetMapping("/rooms") public List<RoomResponse> rooms(){return service.listRooms();}
 @GetMapping("/reservations") public List<ReservationResponse> reservations(){return service.getAllReservations();}
 @PostMapping("/reservations") @ResponseStatus(HttpStatus.CREATED)
 public ReservationResponse create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody CreateReservationRequest request){return service.create(jwt.getSubject(),request);}
 @PatchMapping("/reservations/{id}/approve") public ReservationResponse approve(@PathVariable("id") Long id,@AuthenticationPrincipal Jwt jwt){return service.decide(id,Status.APPROVED,jwt.getSubject());}
 @PatchMapping("/reservations/{id}/reject") public ReservationResponse reject(@PathVariable("id") Long id,@AuthenticationPrincipal Jwt jwt){return service.decide(id,Status.REJECTED,jwt.getSubject());}
 @GetMapping("/dashboard") public DashboardResponse dashboard(){return service.dashboard();}
}
