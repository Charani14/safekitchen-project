package com.safekitchen.service;

import com.safekitchen.dto.DayRow;
import com.safekitchen.model.CleaningLog;
import com.safekitchen.model.Hotel;
import com.safekitchen.model.StockItem;
import com.safekitchen.repository.StockItemRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

// Builds day-wise tracking rows: cleaning, temperature, stock added
@Service
public class DailyTrackingService {

    private final CleaningService cleaningService;
    private final StockItemRepository stockRepository;

    // Spring gives us the services
    public DailyTrackingService(CleaningService cleaningService, StockItemRepository stockRepository) {
        this.cleaningService = cleaningService;
        this.stockRepository = stockRepository;
    }

    // Rows for today and previous days (newest first)
    public List<DayRow> lastDays(Hotel hotel, int days) {
        List<CleaningLog> logs = cleaningService.listForHotel(hotel.getId());
        List<StockItem> stock = stockRepository.findByHotelIdOrderByExpiryDateAsc(hotel.getId());
        List<DayRow> rows = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < days; i++) {
            LocalDate d = today.minusDays(i);
            // cleaning entries of this day
            List<CleaningLog> dayLogs = logs.stream()
                    .filter(l -> d.equals(l.getLogDate()))
                    .toList();
            // average temperature of this day (null if none)
            OptionalDouble od = dayLogs.stream().mapToDouble(CleaningLog::getTemperature).average();
            Double avg = od.isPresent() ? od.getAsDouble() : null;
            // stock entered on this day
            int added = (int) stock.stream().filter(s -> d.equals(s.getEntryDate())).count();
            rows.add(new DayRow(d, dayLogs.size(), avg, added));
        }
        return rows;
    }
}
