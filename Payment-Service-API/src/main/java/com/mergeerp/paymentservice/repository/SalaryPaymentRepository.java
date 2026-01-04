package com.mergeerp.paymentservice.repository;

import com.mergeerp.paymentservice.entity.SalaryPayment;
import com.mergeerp.paymentservice.enums.SalaryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Salary Payment Repository
 * Handles database operations for salary payments
 */
@Repository
public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, UUID> {
    
    List<SalaryPayment> findByEmployeeId(UUID employeeId);
    
    List<SalaryPayment> findBySchoolId(UUID schoolId);
    
    List<SalaryPayment> findByStatus(SalaryStatus status);
    
    List<SalaryPayment> findBySchoolIdAndStatus(UUID schoolId, SalaryStatus status);
    
    Optional<SalaryPayment> findByEmployeeIdAndMonthAndYear(UUID employeeId, Integer month, Integer year);
    
    List<SalaryPayment> findByEmployeeIdAndYear(UUID employeeId, Integer year);
    
    List<SalaryPayment> findBySchoolIdAndMonthAndYear(UUID schoolId, Integer month, Integer year);
}
