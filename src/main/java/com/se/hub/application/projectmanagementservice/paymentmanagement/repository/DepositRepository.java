package com.se.hub.application.projectmanagementservice.paymentmanagement.repository;

import com.se.hub.application.projectmanagementservice.paymentmanagement.entity.Deposit;
import com.se.hub.application.projectmanagementservice.paymentmanagement.entity.DepositStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepositRepository extends JpaRepository<Deposit, String> {
    
    @Query("SELECT d FROM Deposit d WHERE d.user.id = :userId ORDER BY d.createdDate DESC")
    Page<Deposit> findByUserId(@Param("userId") String userId, Pageable pageable);
    
    Optional<Deposit> findByDescriptionIgnoreCase(String description);
    
    @Query("SELECT d FROM Deposit d WHERE d.status = :status ORDER BY d.createdDate DESC")
    Page<Deposit> findByStatus(@Param("status") DepositStatus status, Pageable pageable);
}
