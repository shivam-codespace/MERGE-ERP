package com.mergeerp.feeservice.repository;

import com.mergeerp.feeservice.entity.FeeInvoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface FeeInvoiceRepository extends JpaRepository<FeeInvoice, UUID> {

    Optional<FeeInvoice> findByInvoiceNumber(String invoiceNumber);

    Optional<FeeInvoice> findByStudentIdAndMonthAndYearAndBillingPeriod(
            UUID studentId, Integer month, Integer year, FeeInvoice.BillingPeriod billingPeriod);

    Page<FeeInvoice> findByStudentId(UUID studentId, Pageable pageable);

    Page<FeeInvoice> findBySchoolId(UUID schoolId, Pageable pageable);

    Page<FeeInvoice> findBySchoolIdAndClassId(UUID schoolId, UUID classId, Pageable pageable);

    Page<FeeInvoice> findBySchoolIdAndPaymentStatus(
            UUID schoolId, FeeInvoice.PaymentStatus status, Pageable pageable);

    List<FeeInvoice> findByStudentIdAndPaymentStatusIn(
            UUID studentId, List<FeeInvoice.PaymentStatus> statuses);

    @Query("SELECT COUNT(i) FROM FeeInvoice i WHERE i.schoolId = :schoolId")
    Long countBySchoolId(@Param("schoolId") UUID schoolId);

    @Query("SELECT COUNT(i) FROM FeeInvoice i WHERE i.schoolId = :schoolId AND i.paymentStatus = :status")
    Long countBySchoolIdAndPaymentStatus(
            @Param("schoolId") UUID schoolId, @Param("status") FeeInvoice.PaymentStatus status);

    @Query("SELECT SUM(i.amountPaid) FROM FeeInvoice i WHERE i.schoolId = :schoolId")
    Double sumAmountPaidBySchoolId(@Param("schoolId") UUID schoolId);

    @Query("SELECT SUM(i.pendingAmount) FROM FeeInvoice i WHERE i.schoolId = :schoolId")
    Double sumPendingAmountBySchoolId(@Param("schoolId") UUID schoolId);

    @Query("SELECT COUNT(i) FROM FeeInvoice i WHERE i.schoolId = :schoolId AND i.dueDate < :today AND i.pendingAmount > 0")
    Long countOverdueInvoices(@Param("schoolId") UUID schoolId, @Param("today") LocalDate today);

    @Query("SELECT COUNT(i) FROM FeeInvoice i WHERE i.studentId = :studentId AND i.pendingAmount > 0")
    Integer countPendingInvoicesByStudent(@Param("studentId") UUID studentId);

    @Query("SELECT SUM(i.pendingAmount) FROM FeeInvoice i WHERE i.studentId = :studentId")
    Double sumPendingAmountByStudent(@Param("studentId") UUID studentId);

    @Query("SELECT COUNT(i) FROM FeeInvoice i WHERE i.schoolId = :schoolId AND i.month = :month AND i.year = :year")
    Long countBySchoolIdAndMonthAndYear(
            @Param("schoolId") UUID schoolId, @Param("month") Integer month, @Param("year") Integer year);
}
