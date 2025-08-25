package com.kancraone.erp_core.repository;

import com.kancraone.erp_core.annotation.ReadOnlyRepository;
import com.kancraone.erp_core.annotation.WriteRepository;
import com.kancraone.erp_core.entity.UomEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UomRepository extends JpaRepository<UomEntity, Long>, JpaSpecificationExecutor<UomEntity> {

    /**
     * Find UOM by name (case-insensitive)
     */
    @ReadOnlyRepository
    Optional<UomEntity> findByUomNameIgnoreCase(String uomName);

    /**
     * Check if UOM name exists (case-insensitive), excluding specific ID
     */
    @ReadOnlyRepository
    boolean existsByUomNameIgnoreCaseAndIdNot(String uomName, Long id);

    /**
     * Check if UOM name exists (case-insensitive)
     */
    @ReadOnlyRepository
    boolean existsByUomNameIgnoreCase(String uomName);

    /**
     * Search UOMs by name or description
     */
    @ReadOnlyRepository
    @Query("SELECT u FROM UomEntity u WHERE " +
           "LOWER(u.uomName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.uomDescription) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<UomEntity> searchUoms(@Param("search") String search, Pageable pageable);

    /**
     * Find all UOMs with pagination and search
     */
    @ReadOnlyRepository
    @Query("SELECT u FROM UomEntity u WHERE " +
           "(:search IS NULL OR :search = '' OR " +
           "LOWER(u.uomName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.uomDescription) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:createdBy IS NULL OR :createdBy = '' OR u.createdBy = :createdBy)")
    Page<UomEntity> findAllWithFilters(@Param("search") String search,
                                       @Param("createdBy") String createdBy,
                                       Pageable pageable);

    // Override methods with Write annotations
    @WriteRepository
    @Override
    <S extends UomEntity> S save(S entity);

    @WriteRepository
    @Override
    void delete(UomEntity entity);

    @WriteRepository
    @Override
    void deleteById(Long id);
}
