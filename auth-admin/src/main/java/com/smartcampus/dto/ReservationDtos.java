package com.smartcampus.dto;
import jakarta.validation.constraints.*;
import java.time.*;
public class ReservationDtos {
 public enum Status {PENDING,APPROVED,REJECTED,CANCELLED}
 public record ReservationResponse(Long id,String requester,String room,String date,String startTime,String endTime,Status status,int participants,String reason){}
 public record DashboardResponse(long totalUsers,long totalReservations,long pending,long approved,long rejected,long cancelled){}
 public record RoomResponse(Long id,String name,String building,int capacity){}
 public record CreateReservationRequest(@NotNull Long roomId,@NotNull LocalDate date,@NotNull LocalTime startTime,@NotNull LocalTime endTime,@Min(1) int participants,@NotBlank @Size(max=1000) String reason){}
}
