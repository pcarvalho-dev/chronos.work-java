package com.chronoswork.controllers;

import com.chronoswork.dto.request.*;
import com.chronoswork.enums.TimeLogStatus;
import com.chronoswork.enums.UserRole;
import com.chronoswork.models.User;
import com.chronoswork.models.UserCheckIn;
import com.chronoswork.repositories.UserCheckInRepository;
import com.chronoswork.services.CloudinaryService;
import com.chronoswork.services.LocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeLogControllerTest {

    @Mock
    private UserCheckInRepository timeLogRepository;

    @Mock
    private LocationService locationService;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private TimeLogController timeLogController;

    private User testUser;
    private UserCheckIn testCheckIn;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setRole(UserRole.EMPLOYEE);
        testUser.setCompanyId(1L);

        testCheckIn = new UserCheckIn();
        testCheckIn.setId(1L);
        testCheckIn.setUserId(1L);
        testCheckIn.setUser(testUser);
        testCheckIn.setCheckIn(LocalDateTime.now());
        testCheckIn.setStatus(TimeLogStatus.APPROVED);
    }

    @Test
    void testCheckIn_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, "test image".getBytes()
        );

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(locationService.isValidCoordinates(anyDouble(), anyDouble())).thenReturn(true);
        when(timeLogRepository.findByUserIdAndCheckOutIsNull(1L)).thenReturn(Optional.empty());
        when(cloudinaryService.uploadCheckInPhoto(any())).thenReturn("https://cloudinary.com/photo.jpg");
        when(locationService.getAddressFromCoordinates(anyDouble(), anyDouble())).thenReturn("Test Address");
        when(timeLogRepository.save(any(UserCheckIn.class))).thenReturn(testCheckIn);

        ResponseEntity<?> response = timeLogController.checkIn(file, -23.5505, -46.6333, authentication);

        assertEquals(201, response.getStatusCode().value());
        verify(timeLogRepository, times(1)).save(any(UserCheckIn.class));
    }

    @Test
    void testCheckIn_AlreadyCheckedIn() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, "test image".getBytes()
        );

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(locationService.isValidCoordinates(anyDouble(), anyDouble())).thenReturn(true);
        when(timeLogRepository.findByUserIdAndCheckOutIsNull(1L)).thenReturn(Optional.of(testCheckIn));

        assertThrows(Exception.class, () -> 
                timeLogController.checkIn(file, -23.5505, -46.6333, authentication));
    }

    @Test
    void testCheckOut_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, "test image".getBytes()
        );

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(locationService.isValidCoordinates(anyDouble(), anyDouble())).thenReturn(true);
        when(timeLogRepository.findByUserIdAndCheckOutIsNull(1L)).thenReturn(Optional.of(testCheckIn));
        when(cloudinaryService.uploadCheckInPhoto(any())).thenReturn("https://cloudinary.com/photo.jpg");
        when(locationService.getAddressFromCoordinates(anyDouble(), anyDouble())).thenReturn("Test Address");
        when(timeLogRepository.save(any(UserCheckIn.class))).thenReturn(testCheckIn);

        ResponseEntity<?> response = timeLogController.checkOut(file, -23.5505, -46.6333, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(timeLogRepository, times(1)).save(any(UserCheckIn.class));
    }

    @Test
    void testGetTimeLogs_Success() {
        when(authentication.getPrincipal()).thenReturn(testUser);
        when(timeLogRepository.findByUserIdAndDateRange(eq(1L), any(), any()))
                .thenReturn(Arrays.asList(testCheckIn));

        ResponseEntity<List<UserCheckIn>> response = timeLogController.getTimeLogs(null, null, authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testManualCheckIn_Success() {
        ManualCheckInRequest request = new ManualCheckInRequest();
        request.setCheckIn(LocalDateTime.now());
        request.setReason("Forgot to check in");
        request.setLatitude(-23.5505);
        request.setLongitude(-46.6333);

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(timeLogRepository.findByUserIdAndCheckOutIsNull(1L)).thenReturn(Optional.empty());
        when(timeLogRepository.save(any(UserCheckIn.class))).thenReturn(testCheckIn);

        ResponseEntity<?> response = timeLogController.manualCheckIn(request, authentication);

        assertEquals(201, response.getStatusCode().value());
        verify(timeLogRepository, times(1)).save(any(UserCheckIn.class));
    }

    @Test
    void testManualCheckOut_Success() {
        ManualCheckOutRequest request = new ManualCheckOutRequest();
        request.setTimeLogId(1L);
        request.setCheckOut(LocalDateTime.now());
        request.setReason("Forgot to check out");

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(timeLogRepository.findById(1L)).thenReturn(Optional.of(testCheckIn));
        when(timeLogRepository.save(any(UserCheckIn.class))).thenReturn(testCheckIn);

        ResponseEntity<?> response = timeLogController.manualCheckOut(request, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(timeLogRepository, times(1)).save(any(UserCheckIn.class));
    }

    @Test
    void testApproveTimeLog_Success() {
        ApproveTimeLogRequest request = new ApproveTimeLogRequest();
        request.setTimeLogId(1L);

        testCheckIn.setIsManual(true);
        testCheckIn.setStatus(TimeLogStatus.PENDING_APPROVAL);

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(timeLogRepository.findById(1L)).thenReturn(Optional.of(testCheckIn));
        when(timeLogRepository.save(any(UserCheckIn.class))).thenReturn(testCheckIn);

        ResponseEntity<?> response = timeLogController.approveTimeLog(request, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(timeLogRepository, times(1)).save(any(UserCheckIn.class));
    }

    @Test
    void testRejectTimeLog_Success() {
        RejectTimeLogRequest request = new RejectTimeLogRequest();
        request.setTimeLogId(1L);
        request.setRejectionReason("Invalid reason");

        testCheckIn.setIsManual(true);
        testCheckIn.setStatus(TimeLogStatus.PENDING_APPROVAL);

        when(authentication.getPrincipal()).thenReturn(testUser);
        when(timeLogRepository.findById(1L)).thenReturn(Optional.of(testCheckIn));
        when(timeLogRepository.save(any(UserCheckIn.class))).thenReturn(testCheckIn);

        ResponseEntity<?> response = timeLogController.rejectTimeLog(request, authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(timeLogRepository, times(1)).save(any(UserCheckIn.class));
    }

    @Test
    void testGetPendingTimeLogs_Success() {
        when(timeLogRepository.findByStatusAndIsManual(TimeLogStatus.PENDING_APPROVAL, true))
                .thenReturn(Arrays.asList(testCheckIn));

        ResponseEntity<List<UserCheckIn>> response = timeLogController.getPendingTimeLogs(authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }
}
