package com.example.simplestore.product;

import com.example.simplestore.category.Category;
import com.example.simplestore.category.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.awt.print.Pageable;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

//@DataJpaTest  // Note This annotation drops all business table after testing,
// which conflicts with Flyway
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ProductRepositoryIntegrationTest {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void setUp() {
        // Xóa dữ liệu cũ nếu cần
        productRepository.deleteAll();

        // Khởi tạo và lưu dữ liệu mẫu bằng Java
        Category laptop = new Category();
        laptop.setName("Laptop");
        laptop.setDescription("Laptop A2");
        categoryRepository.save(laptop);

        Product p1 = new Product();
        p1.setId(1L);
        p1.setName("Laptop Asus Zenbook");
        p1.setDescription("Mỏng nhẹ sang trọng");
        p1.setCategory(laptop);
//        p1.setVersion();
        productRepository.save(p1);

        // ... viết tiếp các dữ liệu mẫu khác tương tự
    }

    @Test
    public void saveAndFindById() {
        Optional<Product> optional = productRepository.findById(1L);

        assertEquals(true, optional.isPresent());
        assertEquals(1L, optional.get().getId());
    }

    @Test
    public void countByCategoryId() {

    }

    @Test
    public void findByCategoryId() {
    }

    @Test
    public void searchByKeyword() {
    }

    @Test
    public void searchByKeywordAndCategoryId() {
    }

    @Test
    public void findAll(Pageable pageable) {

    }

    @Test
    public void findWithCategoryById() {

    }

    @Test
    public void findByIdForUpdate() {
    }
    @Test
    public void findByCategoryIdForUpdate() {
    }

}
