package de.propio.property;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@Transactional
class UnitServiceTest {

    @Autowired
    BuildingService buildingService;

    @Autowired
    UnitService unitService;

    @Test
    void units_are_stored_with_building_reference() {
        var now = Instant.now();
        var building = buildingService.createBuilding("Test", "Straße", "12345", "Stadt", null);

        var unit = unitService.createUnit(
                building,
                "EG links",
                UnitType.WOHNUNG,
                new BigDecimal("75.50"),
                3
        );

        assertThat(unit.getId()).isNotNull();
        assertThat(unit.getBuilding().getId()).isEqualTo(building.getId());
        assertThat(unit.getUnitNumber()).isEqualTo("EG links");
        assertThat(unit.getType()).isEqualTo(UnitType.WOHNUNG);
        assertThat(unit.getArea()).isEqualByComparingTo(new BigDecimal("75.50"));
        assertThat(unit.getRooms()).isEqualTo(3);
        assertThat(unit.getCreationDate()).isAfterOrEqualTo(now);
    }

    @Test
    void units_can_be_created_without_optional_fields() {
        var building = buildingService.createBuilding("Test", "Straße", "12345", "Stadt", null);

        var unit = unitService.createUnit(
                building,
                "Stellplatz 1",
                UnitType.STELLPLATZ,
                null,
                null
        );

        assertThat(unit.getArea()).isNull();
        assertThat(unit.getRooms()).isNull();
    }

    @Test
    void units_can_be_listed_by_building() {
        var building1 = buildingService.createBuilding("Gebäude 1", "Straße", "12345", "Stadt", null);
        var building2 = buildingService.createBuilding("Gebäude 2", "Straße", "12345", "Stadt", null);

        unitService.createUnit(building1, "EG", UnitType.WOHNUNG, null, null);
        unitService.createUnit(building1, "1.OG", UnitType.WOHNUNG, null, null);
        unitService.createUnit(building2, "EG", UnitType.GEBAUDE, null, null);

        var unitsBuilding1 = unitService.listByBuilding(building1, PageRequest.ofSize(10));
        var unitsBuilding2 = unitService.listByBuilding(building2, PageRequest.ofSize(10));

        assertThat(unitsBuilding1).hasSize(2);
        assertThat(unitsBuilding2).hasSize(1);
    }

    @Test
    void unit_number_is_validated() {
        var building = buildingService.createBuilding("Test", "Straße", "12345", "Stadt", null);

        assertThatThrownBy(() -> unitService.createUnit(
                building,
                "X".repeat(Unit.UNIT_NUMBER_MAX_LENGTH + 1),
                UnitType.WOHNUNG,
                null,
                null
        )).isInstanceOf(IllegalArgumentException.class);
    }
}
