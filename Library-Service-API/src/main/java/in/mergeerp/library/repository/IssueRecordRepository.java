package in.mergeerp.library.repository;

import in.mergeerp.library.entity.IssueRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IssueRecordRepository extends JpaRepository<IssueRecord, UUID> {

    Optional<IssueRecord> findByIdAndStatus(UUID id, IssueRecord.IssueStatus status);

    @Query("SELECT ir FROM IssueRecord ir WHERE ir.memberId = :memberId AND ir.bookId = :bookId AND ir.status = 'ISSUED'")
    Optional<IssueRecord> findActiveIssueByMemberAndBook(@Param("memberId") UUID memberId, 
                                                          @Param("bookId") UUID bookId);

    List<IssueRecord> findByMemberIdAndStatus(UUID memberId, IssueRecord.IssueStatus status);

    @Query("SELECT ir FROM IssueRecord ir WHERE " +
           "(:memberId IS NULL OR ir.memberId = :memberId) AND " +
           "(:bookId IS NULL OR ir.bookId = :bookId) AND " +
           "(:status IS NULL OR ir.status = :status)")
    Page<IssueRecord> searchIssueRecords(@Param("memberId") UUID memberId,
                                         @Param("bookId") UUID bookId,
                                         @Param("status") IssueRecord.IssueStatus status,
                                         Pageable pageable);
}
