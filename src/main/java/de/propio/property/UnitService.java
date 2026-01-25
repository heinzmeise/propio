package de.propio.property;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class UnitService {

    private final UnitRepository unitRepository;

    UnitService(UnitRepository unitRepository) {
        this.unitRepository = unitRepository;
    }

    @Transactional
    public Unit createUnit(Building building, String unitNumber, UnitType type,
                           @Nullable BigDecimal area, @Nullable Integer rooms) {
        var unit = new Unit(building, unitNumber, type, Instant.now());
        unit.setArea(area);
        unit.setRooms(rooms);
        return unitRepository.saveAndFlush(unit);
    }

    @Transactional(readOnly = true)
    public List<Unit> listByBuilding(Building building, Pageable pageable) {
        return unitRepository.findByBuilding(building, pageable).toList();
    }
}
