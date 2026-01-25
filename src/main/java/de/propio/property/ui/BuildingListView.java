package de.propio.property.ui;

import de.propio.base.ui.ViewToolbar;
import de.propio.property.Building;
import de.propio.property.BuildingService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.Optional;

import static com.vaadin.flow.spring.data.VaadinSpringDataHelpers.toSpringPageRequest;

@Route("buildings")
@PageTitle("Gebäude")
@Menu(order = 1, icon = "vaadin:building", title = "Gebäude")
class BuildingListView extends VerticalLayout {

    private final BuildingService buildingService;

    final TextField name;
    final TextField street;
    final TextField zipCode;
    final TextField city;
    final IntegerField constructionYear;
    final Button createBtn;
    final Grid<Building> buildingGrid;

    BuildingListView(BuildingService buildingService) {
        this.buildingService = buildingService;

        name = new TextField();
        name.setPlaceholder("Name");
        name.setAriaLabel("Gebäudename");
        name.setMaxLength(Building.NAME_MAX_LENGTH);
        name.setMinWidth("10em");

        street = new TextField();
        street.setPlaceholder("Straße + Nr.");
        street.setAriaLabel("Straße");
        street.setMinWidth("10em");

        zipCode = new TextField();
        zipCode.setPlaceholder("PLZ");
        zipCode.setAriaLabel("Postleitzahl");
        zipCode.setWidth("6em");

        city = new TextField();
        city.setPlaceholder("Stadt");
        city.setAriaLabel("Stadt");
        city.setMinWidth("8em");

        constructionYear = new IntegerField();
        constructionYear.setPlaceholder("Baujahr");
        constructionYear.setAriaLabel("Baujahr");
        constructionYear.setWidth("6em");
        constructionYear.setMin(1800);
        constructionYear.setMax(2100);

        createBtn = new Button("Hinzufügen", event -> createBuilding());
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        buildingGrid = new Grid<>();
        buildingGrid.setItems(query -> buildingService.list(toSpringPageRequest(query)).stream());
        buildingGrid.addColumn(Building::getName).setHeader("Name");
        buildingGrid.addColumn(building -> building.getStreet() + ", " + building.getCity()).setHeader("Adresse");
        buildingGrid.addColumn(building -> Optional.ofNullable(building.getConstructionYear())
                .map(String::valueOf).orElse("-")).setHeader("Baujahr");
        buildingGrid.setEmptyStateText("Keine Gebäude vorhanden");
        buildingGrid.setSizeFull();
        buildingGrid.addThemeVariants(GridVariant.LUMO_NO_BORDER);

        buildingGrid.addItemClickListener(event -> {
            var building = event.getItem();
            if (building.getId() != null) {
                getUI().ifPresent(ui -> ui.navigate("buildings/" + building.getId() + "/units"));
            }
        });

        setSizeFull();
        setPadding(false);
        setSpacing(false);
        getStyle().setOverflow(Style.Overflow.HIDDEN);

        add(new ViewToolbar("Gebäude", ViewToolbar.group(name, street, zipCode, city, constructionYear, createBtn)));
        add(buildingGrid);
    }

    private void createBuilding() {
        if (name.getValue().isBlank() || street.getValue().isBlank() ||
            zipCode.getValue().isBlank() || city.getValue().isBlank()) {
            Notification.show("Bitte alle Pflichtfelder ausfüllen", 3000, Notification.Position.BOTTOM_END)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        buildingService.createBuilding(
                name.getValue(),
                street.getValue(),
                zipCode.getValue(),
                city.getValue(),
                constructionYear.getValue()
        );
        buildingGrid.getDataProvider().refreshAll();
        clearForm();
        Notification.show("Gebäude hinzugefügt", 3000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void clearForm() {
        name.clear();
        street.clear();
        zipCode.clear();
        city.clear();
        constructionYear.clear();
    }
}
