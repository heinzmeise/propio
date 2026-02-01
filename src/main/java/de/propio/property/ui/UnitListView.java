package de.propio.property.ui;

import de.propio.base.ui.ViewToolbar;
import de.propio.property.Building;
import de.propio.property.BuildingService;
import de.propio.property.Unit;
import de.propio.property.UnitService;
import de.propio.property.UnitType;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.util.Optional;

import static com.vaadin.flow.spring.data.VaadinSpringDataHelpers.toSpringPageRequest;

@Route("buildings/{buildingId}/units")
@PageTitle("Einheiten")
class UnitListView extends VerticalLayout implements BeforeEnterObserver {

    private final BuildingService buildingService;
    private final UnitService unitService;

    private Building building;

    final TextField unitNumber;
    final ComboBox<UnitType> type;
    final NumberField area;
    final IntegerField rooms;
    final Button createBtn;
    final Grid<Unit> unitGrid;

    UnitListView(BuildingService buildingService, UnitService unitService) {
        this.buildingService = buildingService;
        this.unitService = unitService;

        unitNumber = new TextField();
        unitNumber.setPlaceholder("Einheitsnummer");
        unitNumber.setAriaLabel("Einheitsnummer");
        unitNumber.setMaxLength(Unit.UNIT_NUMBER_MAX_LENGTH);
        unitNumber.setMinWidth("10em");

        type = new ComboBox<>();
        type.setItems(UnitType.values());
        type.setItemLabelGenerator(UnitType::getDisplayName);
        type.setValue(UnitType.WOHNUNG);
        type.setAriaLabel("Typ");
        type.setWidth("10em");

        area = new NumberField();
        area.setPlaceholder("Fläche (m²)");
        area.setAriaLabel("Fläche in Quadratmeter");
        area.setWidth("8em");
        area.setMin(0);

        rooms = new IntegerField();
        rooms.setPlaceholder("Zimmer");
        rooms.setAriaLabel("Anzahl Zimmer");
        rooms.setWidth("6em");
        rooms.setMin(1);

        createBtn = new Button("Hinzufügen", event -> createUnit());
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        unitGrid = new Grid<>();
        unitGrid.addColumn(Unit::getUnitNumber).setHeader("Einheitsnummer");
        unitGrid.addColumn(unit -> unit.getType().getDisplayName()).setHeader("Typ");
        unitGrid.addColumn(unit -> Optional.ofNullable(unit.getArea())
                .map(a -> a + " m²").orElse("-")).setHeader("Fläche");
        unitGrid.addColumn(unit -> Optional.ofNullable(unit.getRooms())
                .map(String::valueOf).orElse("-")).setHeader("Zimmer");
        unitGrid.setEmptyStateText("Keine Einheiten vorhanden");
        unitGrid.setSizeFull();
        unitGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle().setOverflow(Style.Overflow.HIDDEN);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var buildingId = event.getRouteParameters().get("buildingId")
                .map(Long::parseLong)
                .orElse(null);

        if (buildingId == null) {
            event.forwardTo("buildings");
            return;
        }

        var optionalBuilding = buildingService.findById(buildingId);
        if (optionalBuilding.isEmpty()) {
            event.forwardTo("buildings");
            return;
        }

        this.building = optionalBuilding.get();
        unitGrid.setItems(query -> unitService.listByBuilding(building, toSpringPageRequest(query)).stream());

        removeAll();
        add(new ViewToolbar("Einheiten: " + building.getName(),
                ViewToolbar.group(unitNumber, type, area, rooms, createBtn)));
        add(unitGrid);
    }

    private void createUnit() {
        if (unitNumber.getValue().isBlank()) {
            Notification.show("Bitte Einheitsnummer eingeben", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        BigDecimal areaValue = area.getValue() != null ? BigDecimal.valueOf(area.getValue()) : null;

        unitService.createUnit(
                building,
                unitNumber.getValue(),
                type.getValue(),
                areaValue,
                rooms.getValue()
        );
        unitGrid.getDataProvider().refreshAll();
        clearForm();
        Notification.show("Einheit hinzugefügt", 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void clearForm() {
        unitNumber.clear();
        type.setValue(UnitType.WOHNUNG);
        area.clear();
        rooms.clear();
    }
}
