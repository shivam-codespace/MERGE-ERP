package com.mergeerp.paymentservice.repository;

import com.mergeerp.paymentservice.entity.PaymentTransaction;
import com.mergeerp.paymentservice.enums.PaymentPurpose;
import com.mergeerp.paymentservice.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Payment Transaction Repository
 * Handles database operations for payment transactions
 */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, UUID> {
    
    Optional<PaymentTransaction> findByTransactionId(String transactionId);
    
    Optional<PaymentTransaction> findByOrderId(String orderId);
    
    List<PaymentTransaction> findBySchoolId(UUID schoolId);
    
    List<PaymentTransaction> findByParentId(UUID parentId);
    
    List<PaymentTransaction> findByEmployeeId(UUID employeeId);
    
    List<PaymentTransaction> findByStudentId(UUID studentId);
    
    List<PaymentTransaction> findByPurpose(PaymentPurpose purpose);
    
    List<PaymentTransaction> findByPaymentStatus(PaymentStatus status);
    
    List<PaymentTransaction> findBySchoolIdAndPurpose(UUID schoolId, PaymentPurpose purpose);
    
    List<PaymentTransaction> findBySchoolIdAndPaymentStatus(UUID schoolId, PaymentStatus status);
}
