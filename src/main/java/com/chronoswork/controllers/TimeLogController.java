package com.chronoswork.controllers;

import com.chronoswork.dto.request.*;
import com.chronoswork.enums.TimeLogStatus;
import com.chronoswork.exceptions.BadRequestException;
import com.chronoswork.models.User;
import com.chronoswork.models.UserCheckIn;
import com.chronoswork.repositories.UserCheckInRepository;
import com.chronoswork.services.CloudinaryService;
import com.chronoswork.services.LocationService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/timelog")
public class TimeLogController {
    
    private final UserCheckInRepository timeLogRepository;
    private final LocationService locationService;
    private final CloudinaryService cloudinaryService;
    
    public TimeLogController(
            UserCheckInRepository timeLogRepository,
            LocationService locationService,
            CloudinaryService cloudinaryService) {
        this.timeLogRepository = timeLogRepository;
        this.locationService = locationService;
        this.cloudinaryService = cloudinaryService;
    }
    
    @PostMapping("/checkin")
    public ResponseEntity<?> checkIn(
            @RequestParam("file") MultipartFile file,
            @RequestParam("latitude") Double latitude,
            @RequestParam("longitude") Double longitude,
            Authentication authentication) {
        
        if (file.isEmpty()) {
            throw new BadRequestException("Photo is required for check-in");
        }
        
        if (!locationService.isValidCoordinates(latitude, longitude)) {
            throw new BadRequestException("Invalid coordinates");
        }
        
        User user = (User) authentication.getPrincipal();
        
        if (timeLogRepository.findByUserIdAndCheckOutIsNull(user.getId()).isPresent()) {
            throw new BadRequestException("User already checked in");
        }
        
        try {
            String photoUrl = cloudinaryService.uploadCheckInPhoto(file);
            String location = locationService.getAddressFromCoordinates(latitude, longitude);
            
            UserCheckIn checkIn = new UserCheckIn();
            checkIn.setUserId(user.getId());
            checkIn.setUser(user);
            checkIn.setCheckIn(LocalDateTime.now());
            checkIn.setCheckInPhoto(photoUrl);
            checkIn.setLatitude(BigDecimal.valueOf(latitude));
            checkIn.setLongitude(BigDecimal.valueOf(longitude));
            checkIn.setCheckInLocation(location);
            checkIn.setStatus(TimeLogStatus.APPROVED);
            
            checkIn = timeLogRepository.save(checkIn);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Checked in successfully");
            response.put("checkIn", checkIn);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            throw new BadRequestException("Error uploading photo");
        }
    }
    
    @PostMapping("/checkout")
    public ResponseEntity<?> checkOut(
            @RequestParam("file") MultipartFile file,
            @RequestParam("latitude") Double latitude,
            @RequestParam("longitude") Double longitude,
            Authentication authentication) {
        
        if (file.isEmpty()) {
            throw new BadRequestException("Photo is required for check-out");
        }
        
        if (!locationService.isValidCoordinates(latitude, longitude)) {
            throw new BadRequestException("Invalid coordinates");
        }
        
        User user = (User) authentication.getPrincipal();
        UserCheckIn timeLog = timeLogRepository.findByUserIdAndCheckOutIsNull(user.getId())
                .orElseThrow(() -> new BadRequestException("User not checked in"));
        
        try {
            String photoUrl = cloudinaryService.uploadCheckInPhoto(file);
            String location = locationService.getAddressFromCoordinates(latitude, longitude);
            
            timeLog.setCheckOut(LocalDateTime.now());
            timeLog.setCheckOutPhoto(photoUrl);
            timeLog.setOutLatitude(BigDecimal.valueOf(latitude));
            timeLog.setOutLongitude(BigDecimal.valueOf(longitude));
            timeLog.setCheckOutLocation(location);
            
            timeLog = timeLogRepository.save(timeLog);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Checked out successfully");
            response.put("timeLog", timeLog);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new BadRequestException("Error uploading photo");
        }
    }
    
    @GetMapping
    public ResponseEntity<List<UserCheckIn>> getTimeLogs(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            Authentication authentication) {
        
        User user = (User) authentication.getPrincipal();
        List<UserCheckIn> timeLogs = timeLogRepository.findByUserIdAndDateRange(user.getId(), startDate, endDate);
        return ResponseEntity.ok(timeLogs);
    }
    
    @PostMapping("/manual-checkin")
    public ResponseEntity<?> manualCheckIn(@Valid @RequestBody ManualCheckInRequest request, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        
        if (timeLogRepository.findByUserIdAndCheckOutIsNull(user.getId()).isPresent()) {
            throw new BadRequestException("Você já possui um check-in ativo. Faça o check-out primeiro.");
        }
        
        UserCheckIn checkIn = new UserCheckIn();
        checkIn.setUserId(user.getId());
        checkIn.setUser(user);
        checkIn.setCheckIn(request.getCheckIn());
        checkIn.setCheckInLocation(request.getCheckInLocation());
        if (request.getLatitude() != null) checkIn.setLatitude(BigDecimal.valueOf(request.getLatitude()));
        if (request.getLongitude() != null) checkIn.setLongitude(BigDecimal.valueOf(request.getLongitude()));
        checkIn.setIsManual(true);
        checkIn.setReason(request.getReason());
        checkIn.setStatus(TimeLogStatus.PENDING_APPROVAL);
        
        checkIn = timeLogRepository.save(checkIn);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Lançamento manual de check-in criado. Aguardando aprovação.");
        response.put("checkIn", checkIn);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/manual-checkout")
    public ResponseEntity<?> manualCheckOut(@Valid @RequestBody ManualCheckOutRequest request, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        UserCheckIn timeLog = timeLogRepository.findById(request.getTimeLogId())
                .filter(tl -> tl.getUserId().equals(user.getId()))
                .orElseThrow(() -> new BadRequestException("Registro de ponto não encontrado"));
        
        if (timeLog.getCheckOut() != null) {
            throw new BadRequestException("Este registro já possui check-out");
        }
        
        timeLog.setCheckOut(request.getCheckOut());
        timeLog.setCheckOutLocation(request.getCheckOutLocation());
        if (request.getOutLatitude() != null) timeLog.setOutLatitude(BigDecimal.valueOf(request.getOutLatitude()));
        if (request.getOutLongitude() != null) timeLog.setOutLongitude(BigDecimal.valueOf(request.getOutLongitude()));
        timeLog.setIsManual(true);
        timeLog.setReason(request.getReason());
        timeLog.setStatus(TimeLogStatus.PENDING_APPROVAL);
        
        timeLog = timeLogRepository.save(timeLog);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Lançamento manual de check-out criado. Aguardando aprovação.");
        response.put("timeLog", timeLog);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/approve")
    public ResponseEntity<?> approveTimeLog(@Valid @RequestBody ApproveTimeLogRequest request, Authentication authentication) {
        User approver = (User) authentication.getPrincipal();
        UserCheckIn timeLog = timeLogRepository.findById(request.getTimeLogId())
                .orElseThrow(() -> new BadRequestException("Registro de ponto não encontrado"));
        
        if (!timeLog.getIsManual()) {
            throw new BadRequestException("Este registro não é um lançamento manual");
        }
        
        if (timeLog.getStatus() != TimeLogStatus.PENDING_APPROVAL) {
            throw new BadRequestException("Este registro já foi processado");
        }
        
        timeLog.setStatus(TimeLogStatus.APPROVED);
        timeLog.setApprover(approver);
        timeLog.setApproverId(approver.getId());
        timeLog.setApprovalDate(LocalDateTime.now());
        
        timeLog = timeLogRepository.save(timeLog);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Lançamento manual aprovado com sucesso");
        response.put("timeLog", timeLog);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/reject")
    public ResponseEntity<?> rejectTimeLog(@Valid @RequestBody RejectTimeLogRequest request, Authentication authentication) {
        User approver = (User) authentication.getPrincipal();
        UserCheckIn timeLog = timeLogRepository.findById(request.getTimeLogId())
                .orElseThrow(() -> new BadRequestException("Registro de ponto não encontrado"));
        
        if (!timeLog.getIsManual()) {
            throw new BadRequestException("Este registro não é um lançamento manual");
        }
        
        if (timeLog.getStatus() != TimeLogStatus.PENDING_APPROVAL) {
            throw new BadRequestException("Este registro já foi processado");
        }
        
        timeLog.setStatus(TimeLogStatus.REJECTED);
        timeLog.setApprover(approver);
        timeLog.setApproverId(approver.getId());
        timeLog.setApprovalDate(LocalDateTime.now());
        timeLog.setRejectionReason(request.getRejectionReason());
        
        timeLog = timeLogRepository.save(timeLog);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Lançamento manual rejeitado");
        response.put("timeLog", timeLog);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/pending")
    public ResponseEntity<List<UserCheckIn>> getPendingTimeLogs(Authentication authentication) {
        List<UserCheckIn> pendingLogs = timeLogRepository.findByStatusAndIsManual(TimeLogStatus.PENDING_APPROVAL, true);
        return ResponseEntity.ok(pendingLogs);
    }
}
