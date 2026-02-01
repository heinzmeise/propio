package de.propio.property;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class BuildingService {

    private final BuildingRepository buildingRepository;

    BuildingService(BuildingRepository buildingRepository) {
        this.buildingRepository = buildingRepository;
    }

    @Transactional
    public Building createBuilding(String name, String street, String zipCode, String city,
                                   @Nullable Integer constructionYear) {
        var building = new Building(name, street, zipCode, city, Instant.now());
        building.setConstructionYear(constructionYear);
        return buildingRepository.saveAndFlush(building);
    }

    @Transactional(readOnly = true)
    public List<Building> list(Pageable pageable) {
        return buildingRepository.findAllBy(pageable).toList();
    }

    @Transactional(readOnly = true)
    public Optional<Building> findById(Long id) {
        return buildingRepository.findById(id);
    }
}
