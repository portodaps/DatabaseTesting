package com.praktikum.database.testing.library.performance;

import com.praktikum.database.testing.library.BaseDatabaseTest;
import com.praktikum.database.testing.library.dao.UserDAO;
import com.praktikum.database.testing.library.dao.BookDAO;
// ...imports lain...
import com.github.javafaker.Faker;
import com.praktikum.database.testing.library.model.Book;
import com.praktikum.database.testing.library.model.User;

import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Database Performance Test Suite")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DatabasePerformanceTest extends BaseDatabaseTest {

    private static final Logger logger = Logger.getLogger(DatabasePerformanceTest.class.getName());

    // DAO dependencies
    private static UserDAO userDAO;
    private static BookDAO bookDAO;
    private static Faker faker;

    // Test data trackers
    private static List<Integer> testUserIds;
    private static List<Integer> testBookIds;

    // Performance thresholds (ms)
    private static final long BULK_INSERT_THRESHOLD = 5000; // 5 seconds
    private static final long SINGLE_QUERY_THRESHOLD = 100; // 100 ms
    private static final long BULK_QUERY_THRESHOLD = 1000;  // 1 second

    @BeforeAll
    static void setUpAll() {
        logger.info("🔥 Starting Performance Tests...");

        userDAO = new UserDAO();
        bookDAO = new BookDAO();
        faker = new Faker();

        testUserIds = new ArrayList<>();
        testBookIds = new ArrayList<>();
    }

    @AfterAll
    static void tearDownAll() throws SQLException {
        logger.info("Performance Tests Completed.");
        cleanupTestData();
    }

    /**
     * Membersihkan seluruh data yang dibuat selama performance test.
     */
    private static void cleanupTestData() throws SQLException {
        logger.info("Cleaning up performance test data...");

        long start = System.currentTimeMillis();

        for (Integer id : testBookIds) {
            try {
                bookDAO.delete(id);
            } catch (Exception e) {
                logger.warning("Failed to cleanup book ID: " + id);
            }
        }

        for (Integer id : testUserIds) {
            try {
                userDAO.delete(id);
            } catch (Exception e) {
                logger.warning("Failed to cleanup user ID: " + id);
            }
        }

        long duration = System.currentTimeMillis() - start;
        logger.info("Cleanup completed in " + duration + " ms");
    }

    // -------------------------------------------------------------------------
    // BULK INSERT PERFORMANCE TESTS
    // -------------------------------------------------------------------------

    @Test
    @Order(1)
    @DisplayName("TC501: Bulk INSERT performance - 100 users")
    void testBulkInsertPerformance_100Users() throws SQLException {

        int count = 100;
        logger.info("Inserting " + count + " users...");

        long start = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            User user = createTestUser(i);
            User created = userDAO.create(user);
            testUserIds.add(created.getUserId());
        }

        long duration = System.currentTimeMillis() - start;

        assertThat(testUserIds).hasSize(count);
        assertThat(duration).isLessThan(BULK_INSERT_THRESHOLD);

        double avg = (double) duration / count;
        double throughput = (count * 1000.0) / duration;

        logger.info("TC501 PASSED: Inserted " + count + " users in " + duration + " ms");
        logger.info("Average: " + String.format("%.2f", avg) + " ms");
        logger.info("Throughput: " + String.format("%.2f", throughput) + " inserts/sec");
    }

    @Test
    @Order(2)
    @DisplayName("TC502: Bulk INSERT performance - 100 books")
    void testBulkInsertPerformance_100Books() throws SQLException {

        int count = 100;
        logger.info("Inserting " + count + " books...");

        long start = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            Book book = createTestBook(i);
            Book created = bookDAO.create(book);
            testBookIds.add(created.getBookId());
        }

        long duration = System.currentTimeMillis() - start;

        assertThat(testBookIds).hasSize(count);
        assertThat(duration).isLessThan(BULK_INSERT_THRESHOLD);

        double avg = (double) duration / count;

        logger.info("TC502 PASSED: Inserted " + count + " books in " + duration + " ms");
        logger.info("Average: " + String.format("%.2f", avg) + " ms");
    }

    // -------------------------------------------------------------------------
    // QUERY PERFORMANCE TESTS
    // -------------------------------------------------------------------------

    @Test
    @Order(3)
    @DisplayName("TC503: SELECT ALL performance - Find all users")
    void testSelectAllUsers() throws SQLException {

        long start = System.currentTimeMillis();
        List<User> users = userDAO.findAll();
        long duration = System.currentTimeMillis() - start;

        assertThat(users).isNotEmpty();
        assertThat(duration).isLessThan(BULK_QUERY_THRESHOLD);

        logger.info("TC503 PASSED: Retrieved " + users.size() + " users in " + duration + " ms");
    }

    @Test
    @Order(4)
    @DisplayName("TC504: SELECT ALL performance - Find all books")
    void testSelectAllBooks() throws SQLException {

        long start = System.currentTimeMillis();
        List<Book> books = bookDAO.findAll();
        long duration = System.currentTimeMillis() - start;

        assertThat(books).isNotEmpty();
        assertThat(duration).isLessThan(BULK_QUERY_THRESHOLD);

        logger.info("TC504 PASSED: Retrieved " + books.size() + " books in " + duration + " ms");
    }

    @Test
    @Order(5)
    @DisplayName("TC505: Individual SELECT performance - Find user by ID")
    void testIndividualSelectUserById() throws SQLException {

        int count = Math.min(50, testUserIds.size());
        long total = 0, min = Long.MAX_VALUE, max = Long.MIN_VALUE;

        for (int i = 0; i < count; i++) {
            int id = testUserIds.get(i);

            long start = System.nanoTime();
            userDAO.findById(id);
            long end = System.nanoTime();

            long time = end - start;
            total += time;
            min = Math.min(min, time);
            max = Math.max(max, time);
        }

        long avgMs = (total / count) / 1_000_000;

        assertThat(avgMs).isLessThan(SINGLE_QUERY_THRESHOLD);

        logger.info("TC505 PASSED: " + count + " individual queries");
        logger.info("Average: " + avgMs + " ms");
        logger.info("Min: " + (min / 1_000_000) + " ms");
        logger.info("Max: " + (max / 1_000_000) + " ms");
    }

    @Test
    @Order(6)
    @DisplayName("TC506: Individual SELECT performance - Find book by ID")
    void testIndividualSelectBookById() throws SQLException {

        int count = Math.min(50, testBookIds.size());
        long total = 0;

        for (int i = 0; i < count; i++) {
            int id = testBookIds.get(i);

            long start = System.nanoTime();
            bookDAO.findById(id);
            long end = System.nanoTime();

            total += (end - start);
        }

        long avgMs = (total / count) / 1_000_000;

        assertThat(avgMs).isLessThan(SINGLE_QUERY_THRESHOLD);

        logger.info("TC506 PASSED: Average book query time = " + avgMs + " ms");
    }


    // -------------------------------------------------------------------------
    // UPDATE PERFORMANCE TESTS
    // -------------------------------------------------------------------------

    @Test
    @Order(7)
    @DisplayName("TC507: Bulk UPDATE performance - Update 50 users")
    void testBulkUpdateUsers() throws SQLException {

        int count = Math.min(50, testUserIds.size());

        long start = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            int id = testUserIds.get(i);
            User user = userDAO.findById(id).orElseThrow();
            user.setFullName("Updated " + faker.name().fullName());
            userDAO.update(user);
        }

        long duration = System.currentTimeMillis() - start;

        assertThat(duration).isLessThan(BULK_INSERT_THRESHOLD);

        logger.info("TC507 PASSED: Updated " + count + " users in " + duration + " ms");
    }

    @Test
    @Order(8)
    @DisplayName("TC508: Bulk UPDATE performance - Update available copies")
    void testBulkUpdateBookCopies() throws SQLException {

        int count = Math.min(50, testBookIds.size());

        long start = System.currentTimeMillis();

        for (int i = 0; i < count; i++) {
            int id = testBookIds.get(i);
            bookDAO.updateAvailableCopies(id, 3);
        }

        long duration = System.currentTimeMillis() - start;

        assertThat(duration).isLessThan(BULK_INSERT_THRESHOLD);

        logger.info("TC508 PASSED: Updated " + count + " books in " + duration + " ms");
    }


    // -------------------------------------------------------------------------
    // SEARCH PERFORMANCE TESTS
    // -------------------------------------------------------------------------

    @Test
    @Order(9)
    @DisplayName("TC509: SEARCH performance - Search books by title")
    void testSearchBooksByTitle() throws SQLException {

        int count = 10;
        long total = 0;

        for (int i = 0; i < count; i++) {
            long start = System.nanoTime();
            bookDAO.searchByTitle("Test");
            long end = System.nanoTime();
            total += (end - start);
        }

        long avgMs = (total / count) / 1_000_000;

        assertThat(avgMs).isLessThan(200); // search < 200ms

        logger.info("TC509 PASSED: Avg search time = " + avgMs + " ms");
    }

    // -------------------------------------------------------------------------
    // CONNECTION PERFORMANCE TESTS
    // -------------------------------------------------------------------------

    @Test
    @Order(10)
    @DisplayName("TC510: Connection performance - Multiple connection cycles")
    void testConnectionPerformance() throws SQLException {

        int cycles = 20;

        long start = System.currentTimeMillis();

        for (int i = 0; i < cycles; i++) {
            userDAO.findById(testUserIds.get(0)); // each call opens/closes connection
        }

        long duration = System.currentTimeMillis() - start;
        double avg = (double) duration / cycles;

        logger.info("TC510 PASSED: Completed " + cycles + " cycles in " + duration + " ms");
        logger.info("Average: " + String.format("%.2f", avg) + " ms per cycle");
    }

    // -------------------------------------------------------------------------
    // MEMORY & SCALABILITY TESTS
    // -------------------------------------------------------------------------

    @Test
    @Order(11)
    @DisplayName("TC511: Memory usage - Large result set handling")
    void testMemoryUsage() throws SQLException {

        long memBefore = Runtime.getRuntime().totalMemory()
                - Runtime.getRuntime().freeMemory();

        long start = System.currentTimeMillis();
        List<User> users = userDAO.findAll();
        List<Book> books = bookDAO.findAll();
        long duration = System.currentTimeMillis() - start;

        long memAfter = Runtime.getRuntime().totalMemory()
                - Runtime.getRuntime().freeMemory();

        long used = memAfter - memBefore;

        assertThat(users).isNotNull();
        assertThat(books).isNotNull();

        logger.info("TC511 PASSED: Memory usage test completed");
        logger.info("Query time: " + duration + " ms");
        logger.info("Memory used: " + (used / 1024 / 1024) + " MB");
        logger.info("Users retrieved: " + users.size());
        logger.info("Books retrieved: " + books.size());
    }


    // -------------------------------------------------------------------------
    // HELPER METHODS
    // -------------------------------------------------------------------------

    private User createTestUser(int i) {
        return User.builder()
                .username("perf_user_" + i + "_" + System.currentTimeMillis())
                .email("perf" + i + "_" + System.currentTimeMillis() + "@test.com")
                .fullName(faker.name().fullName())
                .phone(faker.phoneNumber().cellPhone())
                .role("member")
                .status("active")
                .build();
    }

    private Book createTestBook(int i) {
        return Book.builder()
                .isbn("978perf" + i + System.currentTimeMillis())
                .title("Performance Test Book " + i + " - " + faker.book().title())
                .authorId(1)
                .publisherId(1)
                .categoryId(1)
                .publicationYear(2020 + (i % 4))
                .pages(200 + (i * 10))
                .language("Indonesian")
                .description("Performance test book description " + i)
                .totalCopies(5)
                .availableCopies(5)
                .price(BigDecimal.valueOf(50000 + (i * 1000)))
                .location("Rak P-" + i)
                .status("available")
                .build();
    }
}
