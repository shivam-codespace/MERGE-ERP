package in.mergeerp.library.service;

import in.mergeerp.library.dto.IssueRequest;
import in.mergeerp.library.dto.IssueResponse;
import in.mergeerp.library.entity.Book;
import in.mergeerp.library.entity.IssueRecord;
import in.mergeerp.library.entity.LibraryMember;
import in.mergeerp.library.exception.BusinessException;
import in.mergeerp.library.exception.ResourceNotFoundException;
import in.mergeerp.library.repository.BookRepository;
import in.mergeerp.library.repository.IssueRecordRepository;
import in.mergeerp.library.repository.LibraryMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class IssueService {

    private final IssueRecordRepository issueRecordRepository;
    private final BookRepository bookRepository;
    private final LibraryMemberRepository memberRepository;

    private static final int ISSUE_PERIOD_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0;

    @Transactional
    public IssueResponse issueBook(IssueRequest request) {
        log.info("Issuing book ID: {} to member ID: {}", request.getBookId(), request.getMemberId());

        // Validate member exists and is active
        LibraryMember member = memberRepository.findByIdAndStatus(request.getMemberId(), LibraryMember.MemberStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active member not found with ID: " + request.getMemberId()));

        // Validate book exists and is active
        Book book = bookRepository.findByIdAndStatus(request.getBookId(), Book.BookStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Active book not found with ID: " + request.getBookId()));

        // Check available copies
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("No available copies of this book");
        }

        // Check if member already has this book issued
        if (issueRecordRepository.findActiveIssueByMemberAndBook(request.getMemberId(), request.getBookId()).isPresent()) {
            throw new BusinessException("This book is already issued to this member");
        }

        // Create issue record
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(ISSUE_PERIOD_DAYS);

        IssueRecord issueRecord = IssueRecord.builder()
                .memberId(request.getMemberId())
                .bookId(request.getBookId())
                .issueDate(issueDate)
                .dueDate(dueDate)
                .status(IssueRecord.IssueStatus.ISSUED)
                .fineAmount(0.0)
                .build();

        IssueRecord savedRecord = issueRecordRepository.save(issueRecord);

        // Update available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        log.info("Book issued successfully. Issue ID: {}", savedRecord.getId());

        return mapToResponse(savedRecord, member.getFullName(), book.getTitle());
    }

    @Transactional
    public IssueResponse returnBook(UUID issueId) {
        log.info("Returning book for issue ID: {}", issueId);

        IssueRecord issueRecord = issueRecordRepository.findByIdAndStatus(issueId, IssueRecord.IssueStatus.ISSUED)
                .orElseThrow(() -> new ResourceNotFoundException("Active issue record not found with ID: " + issueId));

        // Set return date
        LocalDate returnDate = LocalDate.now();
        issueRecord.setReturnDate(returnDate);

        // Calculate fine if overdue
        if (returnDate.isAfter(issueRecord.getDueDate())) {
            long daysOverdue = ChronoUnit.DAYS.between(issueRecord.getDueDate(), returnDate);
            double fine = daysOverdue * FINE_PER_DAY;
            issueRecord.setFineAmount(fine);
            issueRecord.setStatus(IssueRecord.IssueStatus.OVERDUE);
            log.info("Book returned late. Fine calculated: {}", fine);
        } else {
            issueRecord.setStatus(IssueRecord.IssueStatus.RETURNED);
        }

        IssueRecord updatedRecord = issueRecordRepository.save(issueRecord);

        // Update available copies
        Book book = bookRepository.findById(issueRecord.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        log.info("Book returned successfully. Issue ID: {}", issueId);

        LibraryMember member = memberRepository.findById(issueRecord.getMemberId()).orElse(null);
        return mapToResponse(updatedRecord, member != null ? member.getFullName() : null, book.getTitle());
    }

    public IssueResponse getIssueById(UUID id) {
        log.info("Fetching issue record with ID: {}", id);

        IssueRecord issueRecord = issueRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue record not found with ID: " + id));

        LibraryMember member = memberRepository.findById(issueRecord.getMemberId()).orElse(null);
        Book book = bookRepository.findById(issueRecord.getBookId()).orElse(null);

        return mapToResponse(issueRecord, 
                member != null ? member.getFullName() : null,
                book != null ? book.getTitle() : null);
    }

    public Page<IssueResponse> searchIssueRecords(UUID memberId, UUID bookId, String status, Pageable pageable) {
        log.info("Searching issue records with filters - memberId: {}, bookId: {}, status: {}", memberId, bookId, status);

        IssueRecord.IssueStatus issueStatus = null;
        if (status != null) {
            try {
                issueStatus = IssueRecord.IssueStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid status value. Must be ISSUED, RETURNED, or OVERDUE");
            }
        }

        Page<IssueRecord> records = issueRecordRepository.searchIssueRecords(memberId, bookId, issueStatus, pageable);
        
        return records.map(record -> {
            LibraryMember member = memberRepository.findById(record.getMemberId()).orElse(null);
            Book book = bookRepository.findById(record.getBookId()).orElse(null);
            return mapToResponse(record,
                    member != null ? member.getFullName() : null,
                    book != null ? book.getTitle() : null);
        });
    }

    private IssueResponse mapToResponse(IssueRecord record, String memberName, String bookTitle) {
        return IssueResponse.builder()
                .id(record.getId())
                .memberId(record.getMemberId())
                .memberName(memberName)
                .bookId(record.getBookId())
                .bookTitle(bookTitle)
                .issueDate(record.getIssueDate())
                .dueDate(record.getDueDate())
                .returnDate(record.getReturnDate())
                .fineAmount(record.getFineAmount())
                .status(record.getStatus().name())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .build();
    }
}
