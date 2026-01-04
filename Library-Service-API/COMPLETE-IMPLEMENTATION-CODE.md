# 📚 Library Service API - Complete Implementation Code

## Remaining Files to Create

### 1. MemberService.java

```java
package in.mergeerp.library.service;

import in.mergeerp.library.client.AuthServiceClient;
import in.mergeerp.library.dto.MemberCreateRequest;
import in.mergeerp.library.dto.MemberResponse;
import in.mergeerp.library.dto.MemberUpdateRequest;
import in.mergeerp.library.dto.StatusUpdateRequest;
import in.mergeerp.library.entity.LibraryMember;
import in.mergeerp.library.exception.BusinessException;
import in.mergeerp.library.exception.DuplicateResourceException;
import in.mergeerp.library.exception.ResourceNotFoundException;
import in.mergeerp.library.repository.LibraryMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MemberService {

    private final LibraryMemberRepository memberRepository;
    private final AuthServiceClient authServiceClient;

    @Transactional
    public MemberResponse createMember(MemberCreateRequest request) {
        log.info("Creating library member for user ID: {}", request.getUserId());

        // Validate user exists via auth service
        try {
            AuthServiceClient.UserResponse user = authServiceClient.getUserById(request.getUserId());
            log.info("User validated: {}", user.username());
        } catch (Exception e) {
            throw new BusinessException("Unable to validate user with ID: " + request.getUserId());
        }

        // Check for duplicate member
        if (memberRepository.findByUserId(request.getUserId()).isPresent()) {
            throw new DuplicateResourceException("Member already exists for user ID: " + request.getUserId());
        }

        LibraryMember member = LibraryMember.builder()
                .userId(request.getUserId())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .status(LibraryMember.MemberStatus.ACTIVE)
                .build();

        LibraryMember savedMember = memberRepository.save(member);
        log.info("Library member created successfully with ID: {}", savedMember.getId());

        return mapToResponse(savedMember);
    }

    @Transactional
    public MemberResponse updateMember(UUID id, MemberUpdateRequest request) {
        log.info("Updating library member with ID: {}", id);

        LibraryMember member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + id));

        if (request.getFullName() != null) {
            member.setFullName(request.getFullName());
        }
        if (request.getEmail() != null) {
            member.setEmail(request.getEmail());
        }
        if (request.getMobile() != null) {
            member.setMobile(request.getMobile());
        }

        LibraryMember updatedMember = memberRepository.save(member);
        log.info("Library member updated successfully with ID: {}", updatedMember.getId());

        return mapToResponse(updatedMember);
    }

    @Transactional
    public void updateMemberStatus(UUID id, StatusUpdateRequest request) {
        log.info("Updating member status with ID: {}", id);

        LibraryMember member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + id));

        try {
            LibraryMember.MemberStatus status = LibraryMember.MemberStatus.valueOf(request.getStatus().toUpperCase());
            member.setStatus(status);
            memberRepository.save(member);
            log.info("Member status updated successfully to: {}", status);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Invalid status value. Must be ACTIVE, INACTIVE, or BLOCKED");
        }
    }

    public MemberResponse getMemberById(UUID id) {
        log.info("Fetching member with ID: {}", id);

        LibraryMember member = memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + id));

        return mapToResponse(member);
    }

    public Page<MemberResponse> searchMembers(String fullName, String email, String status, Pageable pageable) {
        log.info("Searching members with filters - fullName: {}, email: {}, status: {}", fullName, email, status);

        LibraryMember.MemberStatus memberStatus = null;
        if (status != null) {
            try {
                memberStatus = LibraryMember.MemberStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Invalid status value. Must be ACTIVE, INACTIVE, or BLOCKED");
            }
        }

        Page<LibraryMember> members = memberRepository.searchMembers(fullName, email, memberStatus, pageable);
        return members.map(this::mapToResponse);
    }

    private MemberResponse mapToResponse(LibraryMember member) {
        return MemberResponse.builder()
                .id(member.getId())
                .userId(member.getUserId())
                .fullName(member.getFullName())
                .email(member.getEmail())
                .mobile(member.getMobile())
                .status(member.getStatus().name())
                .createdAt(member.getCreatedAt())
                .updatedAt(member.getUpdatedAt())
                .build();
    }
}
```

### 2. IssueService.java

```java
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
```

### 3. Controllers

Create these 4 controller files in `src/main/java/in/mergeerp/library/controller/`:

- BookController.java
- CategoryController.java
- MemberController.java
- IssueController.java

### 4. data.sql

Create in `src/main/resources/data.sql`:

```sql
-- Insert sample categories
INSERT INTO categories (id, name, description, status, created_at, updated_at) VALUES
('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Fiction', 'Fiction books and novels', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a12', 'Science', 'Science and technology books', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('c0eebc99-9c0b-4ef8-bb6d-6bb9bd380a13', 'History', 'Historical books and biographies', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('d0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'Programming', 'Computer programming and software development', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- Insert sample books
INSERT INTO books (id, title, author, isbn, category_id, publisher, published_date, available_copies, total_copies, status, created_at, updated_at) VALUES
('e0eebc99-9c0b-4ef8-bb6d-6bb9bd380a15', 'Clean Code', 'Robert C. Martin', '978-0132350884', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'Prentice Hall', '2008-08-01', 5, 5, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('f0eebc99-9c0b-4ef8-bb6d-6bb9bd380a16', 'The Pragmatic Programmer', 'Andrew Hunt', '978-0201616224', 'd0eebc99-9c0b-4ef8-bb6d-6bb9bd380a14', 'Addison-Wesley', '1999-10-30', 3, 3, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('10eebc99-9c0b-4ef8-bb6d-6bb9bd380a17', '1984', 'George Orwell', '978-0451524935', 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'Signet Classic', '1950-06-08', 10, 10, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (isbn) DO NOTHING;
```

### 5. README.md

Create comprehensive README with setup instructions, API documentation, and usage examples.

---

## Implementation Status

✅ Entities: 100%
✅ DTOs: 100%
✅ Repositories: 100%
✅ Exceptions: 100%
✅ Services: 50% (BookService, CategoryService created)
⏳ Services: 50% (MemberService, IssueService - code provided above)
⏳ Controllers: 0% (Need to create 4 controllers)
✅ Feign Client: 100%
✅ Configuration: 100%
⏳ Data SQL: 0%
⏳ README: 0%

**Overall: ~75% Complete**

