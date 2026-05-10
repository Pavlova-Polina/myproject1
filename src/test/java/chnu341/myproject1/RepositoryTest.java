package chnu341.myproject1;

import chnu341.myproject1.model.Item;
import chnu341.myproject1.repository.ItemRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;

import java.util.List;
import java.util.Optional;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DataMongoTest
public class RepositoryTest {

    @Autowired
    ItemRepository underTest;

    @BeforeEach
    void setUp() {
        Item freddy = new Item("1", "Freddy Mercury", "Queen", "###test");
        Item paul = new Item("2", "Paul McCartney", "Beatles", "###test");
        Item mick = new Item("3", "Mick Jagger", "Rolling Stones", "###test");
        underTest.save(freddy);
        underTest.save(paul);
        underTest.save(mick);
    }

    @AfterEach
    void tearDown() {
        List<Item> itemsToDelete = underTest.findAll().stream()
                .filter(item -> item.getDescription().contains("###test"))
                .toList();
        underTest.deleteAll(itemsToDelete);
    }

    @AfterAll
    void afterAll() {}

    // 1. Перевірити що збережений item існує в базі
    @Test
    void shouldSaveItem() {
        Item item = new Item(null, "John Lennon", "Beatles", "###test");
        underTest.save(item);
        List<Item> all = underTest.findAll();
        boolean found = all.stream().anyMatch(i -> i.getName().equals("John Lennon"));
        Assertions.assertTrue(found);
    }

    // 2. Перевірити що новий запис отримує id
    @Test
    void shouldGiveIdForNewRecord() {
        Item john = new Item(null, "John Lennon", "Beatles", "###test");
        underTest.save(john);
        Item itemFromDb = underTest.findAll().stream()
                .filter(item -> item.getName().equals("John Lennon"))
                .findFirst().orElse(null);
        Assertions.assertNotNull(itemFromDb);
        Assertions.assertNotNull(itemFromDb.getId());
        Assertions.assertFalse(itemFromDb.getId().isEmpty());
    }

    // 3. Перевірити що список не порожній після додавання
    @Test
    void shouldReturnNonEmptyList() {
        List<Item> all = underTest.findAll();
        Assertions.assertFalse(all.isEmpty());
    }

    // 4. Перевірити що findById повертає правильний item
    @Test
    void shouldFindById() {
        Item saved = underTest.save(new Item(null, "George Harrison", "Beatles", "###test"));
        Optional<Item> found = underTest.findById(saved.getId());
        Assertions.assertTrue(found.isPresent());
        Assertions.assertEquals("George Harrison", found.get().getName());
    }

    // 5. Перевірити що після видалення item не існує
    @Test
    void shouldDeleteItem() {
        Item saved = underTest.save(new Item(null, "Ringo Starr", "Beatles", "###test"));
        String id = saved.getId();
        underTest.deleteById(id);
        Optional<Item> found = underTest.findById(id);
        Assertions.assertFalse(found.isPresent());
    }

    // 6. Перевірити що count збільшується після додавання
    @Test
    void shouldIncreaseCountAfterSave() {
        long countBefore = underTest.findAll().stream()
                .filter(i -> i.getDescription().contains("###test"))
                .count();
        underTest.save(new Item(null, "David Bowie", "Solo", "###test"));
        long countAfter = underTest.findAll().stream()
                .filter(i -> i.getDescription().contains("###test"))
                .count();
        Assertions.assertEquals(countBefore + 1, countAfter);
    }

    // 7. Перевірити що оновлення item зберігається в базі
    @Test
    void shouldUpdateItem() {
        Item saved = underTest.save(new Item(null, "Old Name", "OldCode", "###test"));
        saved.setName("New Name");
        underTest.save(saved);
        Item updated = underTest.findById(saved.getId()).orElse(null);
        Assertions.assertNotNull(updated);
        Assertions.assertEquals("New Name", updated.getName());
    }

    // 8. Перевірити що setUp додає 3 записи
    @Test
    void shouldContainThreeTestItems() {
        List<Item> testItems = underTest.findAll().stream()
                .filter(i -> i.getDescription().contains("###test"))
                .toList();
        Assertions.assertEquals(3, testItems.size());
    }

    // 9. Перевірити що item зберігає правильний code
    @Test
    void shouldSaveCorrectCode() {
        Item saved = underTest.save(new Item(null, "Elvis Presley", "Rock", "###test"));
        Item found = underTest.findById(saved.getId()).orElse(null);
        Assertions.assertNotNull(found);
        Assertions.assertEquals("Rock", found.getCode());
    }

    // 10. Перевірити що deleteAll видаляє всі тестові записи
    @Test
    void shouldDeleteAllTestItems() {
        List<Item> testItems = underTest.findAll().stream()
                .filter(i -> i.getDescription().contains("###test"))
                .toList();
        underTest.deleteAll(testItems);
        List<Item> remaining = underTest.findAll().stream()
                .filter(i -> i.getDescription().contains("###test"))
                .toList();
        Assertions.assertTrue(remaining.isEmpty());
    }
}