package com.lifeos.service;

import com.lifeos.model.Trip;
import com.lifeos.model.TripStatus;
import com.lifeos.repository.TripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TravelService {

    private final TripRepository repo;

    public TravelService(TripRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Trip> getAllTrips() {
        return repo.findAllByOrderByStartDateAscCreatedAtDesc();
    }

    public Trip createTrip(String destination, LocalDate startDate, LocalDate endDate,
                           BigDecimal budget, TripStatus status, String notes) {
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination must not be empty.");
        }
        Trip t = new Trip();
        t.setDestination(destination.trim());
        t.setStartDate(startDate);
        t.setEndDate(endDate);
        t.setBudget(budget);
        t.setStatus(status != null ? status : TripStatus.PLANNED);
        t.setNotes(notes != null ? notes.trim() : null);
        return repo.save(t);
    }

    public boolean deleteTrip(Long id) {
        if (id == null || !repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }
}
