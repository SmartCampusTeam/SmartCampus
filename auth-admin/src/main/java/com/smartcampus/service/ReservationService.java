package com.smartcampus.service;
import com.smartcampus.dto.ReservationDtos.*;
import com.smartcampus.entity.*;
import com.smartcampus.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
@Service
public class ReservationService {
 private final UserRepository users; private final RoomRepository rooms; private final ReservationRepository reservations;
 public ReservationService(UserRepository users,RoomRepository rooms,ReservationRepository reservations){this.users=users;this.rooms=rooms;this.reservations=reservations;}
 private AppUser admin(String email){return users.findByEmail(email).filter(AppUser::isActive).filter(u->u.getRole()==Role.ADMIN).orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"Administrateur requis"));}
 private Room room(Long id){return rooms.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Salle introuvable"));}
 private void availability(Room room,LocalDate day,LocalTime start,LocalTime end,int participants){
  if(!room.isActive()||participants<1||participants>room.getCapacity()||!start.isBefore(end))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Salle, capacite ou creneau invalide");
  if(reservations.overlaps(room.getId(),day,Status.APPROVED,start,end)>0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Salle deja reservee sur ce creneau");
 }
 @Transactional(readOnly=true) public List<RoomResponse> listRooms(){return rooms.findByActiveTrueOrderByNameAsc().stream().map(r->new RoomResponse(r.getId(),r.getName(),r.getBuilding(),r.getCapacity())).toList();}
 @Transactional(readOnly=true) public List<ReservationResponse> getAllReservations(){return reservations.findAllByOrderByIdAsc().stream().map(this::response).toList();}
 @Transactional public ReservationResponse create(String email,CreateReservationRequest q){
  AppUser user=admin(email); Room room=room(q.roomId());
  if(LocalDateTime.of(q.date(),q.startTime()).isBefore(LocalDateTime.now(ZoneId.of("Africa/Casablanca"))))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Le creneau doit etre futur");
  availability(room,q.date(),q.startTime(),q.endTime(),q.participants());
  return response(reservations.save(new Reservation(user,room,q.date(),q.startTime(),q.endTime(),q.participants(),q.reason().trim(),Status.PENDING)));
 }
 @Transactional public ReservationResponse decide(Long id,Status status,String email){
  AppUser user=admin(email);
  Reservation r=reservations.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Reservation introuvable"));
  if(r.getStatus()!=Status.PENDING)throw new ResponseStatusException(HttpStatus.CONFLICT,"Demande deja traitee");
  if(status==Status.APPROVED){Room room=room(r.getRoom().getId());availability(room,r.getDate(),r.getStartTime(),r.getEndTime(),r.getParticipants());}
  r.decide(status,user);return response(r);
 }
 @Transactional(readOnly=true) public DashboardResponse dashboard(){return new DashboardResponse(users.count(),reservations.count(),reservations.countByStatus(Status.PENDING),reservations.countByStatus(Status.APPROVED),reservations.countByStatus(Status.REJECTED));}
 private ReservationResponse response(Reservation r){return new ReservationResponse(r.getId(),r.getRequester().getFullName(),r.getRoom().getName(),r.getDate().toString(),r.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")),r.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")),r.getStatus(),r.getParticipants(),r.getReason());}
}
