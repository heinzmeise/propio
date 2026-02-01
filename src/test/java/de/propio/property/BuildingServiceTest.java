package de.propio.property;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class BuildingServiceTest {

    @Autowired
    BuildingService buildingService;

    @Test
    void buildings_are_stored_in_the_database_with_the_current_timestamp() {
        var now = Instant.now();
        var building = buildingService.createBuilding(
                "Testgebäude",
                "Musterstraße 1",
                "12345",
                "Berlin",
                2020
        );

        assertThat(building.getId()).isNotNull();
        assertThat(building.getName()).isEqualTo("Testgebäude");
        assertThat(building.getStreet()).isEqualTo("Musterstraße 1");
        assertThat(building.getZipCode()).isEqualTo("12345");
        assertThat(building.getCity()).isEqualTo("Berlin");
        assertThat(building.getConstructionYear()).isEqualTo(2020);
        assertThat(building.getCreationDate()).isAfterOrEqualTo(now);
    }

    @Test
    void buildings_can_be_created_without_construction_year() {
        var building = buildingService.createBuilding(
                "Testgebäude",
                "Musterstraße 1",
                "12345",
                "Berlin",
                null
        );

        assertThat(building.getConstructionYear()).isNull();
    }

    @Test
    void buildings_can_be_listed() {
        buildingService.createBuilding("Gebäude 1", "Straße 1", "11111", "Stadt 1", null);
        buildingService.createBuilding("Gebäude 2", "Straße 2", "22222", "Stadt 2", null);

        var buildings = buildingService.list(PageRequest.ofSize(10));
        assertThat(buildings).hasSize(2);
    }

    @Test
    void buildings_can_be_found_by_id() {
        var created = buildingService.createBuilding("Test", "Straße", "12345", "Stadt", null);

        var found = buildingService.findById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test");
    }

    @Test
    void building_name_is_validated() {
        assertThatThrownBy(() -> buildingService.createBuilding(
                "X".repeat(Building.NAME_MAX_LENGTH + 1),
                "Straße",
                "12345",
                "Stadt",
                null
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
