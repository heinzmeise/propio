package de.propio.property;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

interface UnitRepository extends JpaRepository<Unit, Long>, JpaSpecificationExecutor<Unit> {

    Slice<Unit> findAllBy(Pageable pageable);

    Slice<Unit> findByBuilding(Building building, Pageable pageable);
}
