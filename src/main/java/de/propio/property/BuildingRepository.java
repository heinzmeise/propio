package de.propio.property;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface BuildingRepository extends JpaRepository<Building, Long>, JpaSpecificationExecutor<Building> {

    Slice<Building> findAllBy(Pageable pageable);
}
