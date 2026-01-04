package com.mergeerp.feeservice.repository;

import com.mergeerp.feeservice.entity.FeePayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment, UUID> {

    List<FeePayment> findByInvoiceId(UUID invoiceId);

    Page<FeePayment> findByStudentId(UUID studentId, Pageable pageable);

    List<FeePayment> findByStudentIdOrderByPaymentDateDesc(UUID studentId);

    Page<FeePayment> findBySchoolId(UUID schoolId, Pageable pageable);
}
