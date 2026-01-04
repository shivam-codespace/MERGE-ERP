package in.mergeerp.library.repository;

import in.mergeerp.library.entity.LibraryMember;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LibraryMemberRepository extends JpaRepository<LibraryMember, UUID> {

    Optional<LibraryMember> findByUserId(UUID userId);

    Optional<LibraryMember> findByIdAndStatus(UUID id, LibraryMember.MemberStatus status);

    @Query("SELECT m FROM LibraryMember m WHERE " +
           "(:fullName IS NULL OR LOWER(m.fullName) LIKE LOWER(CONCAT('%', :fullName, '%'))) AND " +
           "(:email IS NULL OR LOWER(m.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:status IS NULL OR m.status = :status)")
    Page<LibraryMember> searchMembers(@Param("fullName") String fullName,
                                      @Param("email") String email,
                                      @Param("status") LibraryMember.MemberStatus status,
                                      Pageable pageable);
}
