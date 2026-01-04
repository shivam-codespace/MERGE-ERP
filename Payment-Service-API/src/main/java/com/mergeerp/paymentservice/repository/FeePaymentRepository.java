package com.mergeerp.paymentservice.repository;

import com.mergeerp.paymentservice.entity.FeePayment;
import com.mergeerp.paymentservice.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Fee Payment Repository
 * Handles database operations for student fee payments
 */
@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment, UUID> {
    
    Optional<FeePayment> findByInvoiceNumber(String invoiceNumber);
    
    List<FeePayment> findByStudentId(UUID studentId);
    
    List<FeePayment> findByParentId(UUID parentId);
    
    List<FeePayment> findBySchoolId(UUID schoolId);
    
    List<FeePayment> findByStatus(PaymentStatus status);
    
    List<FeePayment> findByStudentIdAndStatus(UUID studentId, PaymentStatus status);
    
    List<FeePayment> findByStudentIdAndAcademicYear(UUID studentId, String academicYear);
    
    List<FeePayment> findBySchoolIdAndStatus(UUID schoolId, PaymentStatus status);
}
