package com.safekitchen.service;

import com.safekitchen.dto.CleaningForm;
import com.safekitchen.model.CleaningLog;
import com.safekitchen.model.Hotel;
import com.safekitchen.model.User;
import com.safekitchen.repository.CleaningLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Business logic for cleaning logs
@Service
public class CleaningService {

    private final CleaningLogRepository cleaningRepository;

    // Spring gives us the repository
    public CleaningService(CleaningLogRepository cleaningRepository) {
        this.cleaningRepository = cleaningRepository;
    }

    // All logs of a hotel, newest first
    public List<CleaningLog> listForHotel(Long hotelId) {
        return cleaningRepository.findByHotelIdOrderByLogDateDescIdDesc(hotelId);
    }

    // Logs made by one user (My Records)
    public List<CleaningLog> listByUser(Long userId) {
        return cleaningRepository.findByUserIdOrderByIdDesc(userId);
    }

    // Add a cleaning entry (by staff)
    @Transactional
    public void create(CleaningForm form, User actor) {
        Hotel hotel = actor.getHotel();
        // closed hotel cannot add records
        StockService.ensureOpen(hotel);
        // rule: only one log per hotel, per area, per day
        if (cleaningRepository.existsByHotelIdAndAreaAndLogDate(
                hotel.getId(), form.getArea(), form.getLogDate())) {
            throw new BusinessException("Cleaning entry for this area already exists for this day");
        }
        CleaningLog log = new CleaningLog();
        log.setHotel(hotel);
        log.setUser(actor);
        log.setLogDate(form.getLogDate());
        log.setArea(form.getArea());
        log.setWorkDone(form.getWorkDone());
        log.setTemperature(form.getTemperature());
        cleaningRepository.save(log);
    }

    // Logs of one hotel on one day
    public List<CleaningLog> forDay(Long hotelId, java.time.LocalDate day) {
        return cleaningRepository.findByHotelIdAndLogDate(hotelId, day);
    }
}
