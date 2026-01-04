package in.mergeerp.library.service;

import in.mergeerp.library.dto.CategoryRequest;
import in.mergeerp.library.dto.CategoryResponse;
import in.mergeerp.library.dto.StatusUpdateRequest;
import in.mergeerp.library.entity.Category;
import in.mergeerp.library.exception.BusinessException;
import in.mergeerp.library.exception.DuplicateResourceException;
import in.mergeerp.library.exception.ResourceNotFoundException;
import in.mergeerp.library.repository.BookRepository;
import in.mergeerp.library.repository.CategoryRepository;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        log.info("Creating category with name: {}", request.getName());

        // Validate unique name
        if (categoryRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateResourceException("Category with name " + request.getName() + " already exists");
        }

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(Category.CategoryStatus.ACTIVE)
                .build();

        Category savedCategory = categoryRepository.save(category);
        log.info("Category created successfully with ID: {}", savedCategory.getId());

        return mapToResponse(savedCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        log.info("Updating category with ID: {}", id);

        Category category = categoryRepository.findByIdAndStatus(id, Category.CategoryStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        if (request.getName() != null && !request.getName().equals(category.getName())) {
            if (categoryRepository.findByName(request.getName()).isPresent()) {
                throw new DuplicateResourceException("Category with name " + request.getName() + " already exists");
            }
            category.setName(request.getName());
        }

        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }

        Category updatedCategory = categoryRepository.save(category);
        log.info("Category updated successfully with ID: {}", updatedCategory.getId());

        return mapToResponse(updatedCategory);
    }

    @Transactional
    public void updateCategoryStatus(UUID id, StatusUpdateRequest request) {
        log.info("Updating category status with ID: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        try {
            Category.CategoryStatus status = Category.CategoryStatus.valueOf(request.getStatus().toUpperCase());
            category.setStatus(status);
            categoryRepository.save(category);
            log.info("Category status updated successfully to: {}", status);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Invalid status value. Must be ACTIVE or INACTIVE");
        }
    }

    @Transactional
    public void deleteCategory(UUID id) {
        log.info("Soft deleting category with ID: {}", id);

        Category category = categoryRepository.findByIdAndStatus(id, Category.CategoryStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        // Check if category has books
        long bookCount = bookRepository.countByCategoryId(id);
        if (bookCount > 0) {
            throw new BusinessException("Cannot delete category with " + bookCount + " associated books");
        }

        category.setStatus(Category.CategoryStatus.INACTIVE);
        categoryRepository.save(category);
        log.info("Category soft deleted successfully with ID: {}", id);
    }

    public CategoryResponse getCategoryById(UUID id) {
        log.info("Fetching category with ID: {}", id);

        Category category = categoryRepository.findByIdAndStatus(id, Category.CategoryStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        return mapToResponse(category);
    }

    public Page<CategoryResponse> getAllCategories(Pageable pageable) {
        log.info("Fetching all active categories");

        Page<Category> categories = categoryRepository.findByStatus(Category.CategoryStatus.ACTIVE, pageable);
        return categories.map(this::mapToResponse);
    }

    private CategoryResponse mapToResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .status(category.getStatus().name())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
