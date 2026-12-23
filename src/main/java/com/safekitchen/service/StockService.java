package com.safekitchen.service;

import com.safekitchen.dto.StockForm;
import com.safekitchen.model.*;
import com.safekitchen.repository.StockItemRepository;
import com.safekitchen.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// Business logic for stock items and tasks
@Service
public class StockService {

    private final StockItemRepository stockRepository;
    private final UserRepository userRepository;

    // Spring gives us the repositories
    public StockService(StockItemRepository stockRepository, UserRepository userRepository) {
        this.stockRepository = stockRepository;
        this.userRepository = userRepository;
    }

    // List stock of a hotel, with optional search text and VEG/NONVEG filter
    public List<StockItem> listForHotel(Hotel hotel, String q, FoodType type) {
        List<StockItem> items = (q == null || q.isBlank())
                ? stockRepository.findByHotelIdOrderByExpiryDateAsc(hotel.getId())
                : stockRepository.search(hotel.getId(), q.trim());
        if (type != null) {
            items = items.stream().filter(s -> s.getType() == type).toList();
        }
        return items;
    }

    // Get one item, but only if it belongs to the given hotel
    public StockItem find(Long id, Hotel hotel) {
        StockItem s = stockRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Stock item not found"));
        if (!s.getHotel().getId().equals(hotel.getId())) {
            throw new BusinessException("This item does not belong to your hotel");
        }
        return s;
    }

    // Add new stock item (by staff)
    @Transactional
    public StockItem create(StockForm form, User actor) {
        Hotel hotel = actor.getHotel();
        ensureOpen(hotel);
        if (form.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Expired item cannot be added");
        }
        StockItem s = new StockItem();
        s.setHotel(hotel);
        s.setAddedBy(actor);
        s.setMinQuantity(0);
        s.setEntryDate(LocalDate.now());
        copy(form, s);
        return stockRepository.save(s);
    }

    // Edit stock item of own hotel
    @Transactional
    public void update(Long id, StockForm form, User actor) {
        StockItem s = find(id, actor.getHotel());
        copy(form, s);
        stockRepository.save(s);
    }

    // Delete stock item of own hotel
    @Transactional
    public void delete(Long id, User actor) {
        StockItem s = find(id, actor.getHotel());
        stockRepository.delete(s);
    }

    // Manager assigns an action and a staff member to one item (null action = clear task)
    @Transactional
    public void assignTask(Long id, TaskAction action, Long staffId, User manager) {
        StockItem s = find(id, manager.getHotel());
        // clear the task
        if (action == null && staffId == null) {
            s.setTaskAction(null);
            s.setAssignedTo(null);
            s.setTaskDate(null);
            s.setTaskDone(false);
            stockRepository.save(s);
            return;
        }
        if (action == null) {
            throw new BusinessException("Choose a task before assigning staff");
        }
        s.setTaskAction(action);
        s.setTaskDate(LocalDate.now());
        s.setTaskDone(false);
        if (staffId == null) {
            s.setAssignedTo(null);
        } else {
            User staff = userRepository.findById(staffId)
                    .orElseThrow(() -> new BusinessException("Staff not found"));
            if (staff.getRole() != Role.STAFF || staff.getHotel() == null
                    || !staff.getHotel().getId().equals(manager.getHotel().getId())) {
                throw new BusinessException("This staff member does not belong to your hotel");
            }
            s.setAssignedTo(staff);
        }
        stockRepository.save(s);
    }

    // Staff marks an assigned task as done
    @Transactional
    public void markTaskDone(Long id, User staff) {
        StockItem s = find(id, staff.getHotel());
        if (s.getAssignedTo() == null || !s.getAssignedTo().getId().equals(staff.getId())) {
            throw new BusinessException("This task is not assigned to you");
        }
        s.setTaskDone(true);
        stockRepository.save(s);
    }

    // Open (not done) tasks for one staff member
    public List<StockItem> openTasks(User staff) {
        return stockRepository.openTasksFor(staff.getId());
    }

    // Build form from item (used in edit page)
    public StockForm toForm(StockItem s) {
        StockForm f = new StockForm();
        f.setName(s.getName());
        f.setType(s.getType());
        f.setQuantity(s.getQuantity());
        f.setUnit(s.getUnit());
        f.setExpiryDate(s.getExpiryDate());
        return f;
    }

    // Stock added by one user (My Records)
    public List<StockItem> addedBy(Long userId) {
        return stockRepository.findByAddedByIdOrderByIdDesc(userId);
    }

    // Copy form values into entity
    private void copy(StockForm form, StockItem s) {
        s.setName(form.getName());
        s.setType(form.getType());
        s.setQuantity(form.getQuantity());
        s.setUnit(form.getUnit());
        s.setExpiryDate(form.getExpiryDate());
    }

    // Shared rule: closed or missing hotel = no new records
    static void ensureOpen(Hotel hotel) {
        if (hotel == null) {
            throw new BusinessException("Your account has no hotel assigned");
        }
        if (hotel.getStatus() == HotelStatus.CLOSED) {
            throw new BusinessException("Hotel is CLOSED, new records cannot be added");
        }
    }
}
