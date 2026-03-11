package com.example.contact_manager;

import com.example.contact_manager.config.AppConfig;
import com.example.contact_manager.dao.ContactRepository;
import com.example.contact_manager.model.Contact;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = AppConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Transactional
public class ContactRepositoryTests {
    
    private static final Logger log = LoggerFactory.getLogger(ContactRepositoryTests.class);
    
    @Autowired
    private ContactRepository contactRepository;
    
    @BeforeEach
    public void cleanDatabase() {
        log.debug("Очистка базы данных перед тестом");
        contactRepository.deleteAll();
    }
    
    @Test
    @Order(1)
    public void testSaveContact() {
        log.info("Тест: сохранение контакта");
        Contact contact = new Contact("Иван", "Иванов", "+7-999-123-45-67", "ivan@email.com");
        Contact saved = contactRepository.save(contact);
        
        assertNotNull(saved.getId(), "ID не должен быть null");
        assertEquals("Иван", saved.getFirstName());
        assertEquals("Иванов", saved.getLastName());
        
        log.info("Контакт сохранен с ID: {}", saved.getId());
    }
    
    @Test
    @Order(2)
    public void testFindById() {
        log.info("Тест: поиск контакта по ID");
        Contact contact = new Contact("Петр", "Петров", "+7-999-765-43-21", "petr@email.com");
        Contact saved = contactRepository.save(contact);
        
        Optional<Contact> found = contactRepository.findById(saved.getId());
        
        assertTrue(found.isPresent(), "Контакт должен быть найден");
        assertEquals(saved.getId(), found.get().getId());
        
        log.info("Контакт найден: {} {}", found.get().getFirstName(), found.get().getLastName());
    }
    
    @Test
    @Order(3)
    public void testFindAll() {
        log.info("Тест: получение всех контактов");
        contactRepository.save(new Contact("Иван", "Иванов", "+7-999-111-11-11", "ivan1@email.com"));
        contactRepository.save(new Contact("Петр", "Петров", "+7-999-222-22-22", "petr@email.com"));
        contactRepository.save(new Contact("Сергей", "Сергеев", "+7-999-333-33-33", "sergey@email.com"));
        
        List<Contact> contacts = contactRepository.findAll();
        assertEquals(3, contacts.size(), "Должно быть 3 контакта");
        
        log.info("Найдено контактов: {}", contacts.size());
    }
    
    @Test
    @Order(4)
    public void testUpdatePhoneNumber() {
        log.info("Тест: обновление телефона");
        Contact contact = new Contact("Сергей", "Сергеев", "+7-999-111-22-33", "sergey@email.com");
        Contact saved = contactRepository.save(contact);
        
        String newPhone = "+7-999-999-99-99";
        int updated = contactRepository.updatePhoneNumber(saved.getId(), newPhone);
        
        assertEquals(1, updated, "Должна быть обновлена 1 запись");
        
        Contact updatedContact = contactRepository.findById(saved.getId()).orElse(null);
        assertNotNull(updatedContact);
        assertEquals(newPhone, updatedContact.getPhoneNumber());
        
        log.info("Телефон обновлен для контакта ID: {}", saved.getId());
    }
    
    @Test
    @Order(5)
    public void testUpdateEmail() {
        log.info("Тест: обновление email");
        Contact contact = new Contact("Анна", "Иванова", "+7-999-222-33-44", "anna@email.com");
        Contact saved = contactRepository.save(contact);
        
        String newEmail = "anna.new@email.com";
        int updated = contactRepository.updateEmail(saved.getId(), newEmail);
        
        assertEquals(1, updated, "Должна быть обновлена 1 запись");
        
        Contact updatedContact = contactRepository.findById(saved.getId()).orElse(null);
        assertNotNull(updatedContact);
        assertEquals(newEmail, updatedContact.getEmail());
        
        log.info("Email обновлен для контакта ID: {}", saved.getId());
    }
    
    @Test
    @Order(6)
    public void testDeleteById() {
        log.info("Тест: удаление контакта");
        Contact contact = new Contact("Мария", "Петрова", "+7-999-333-44-55", "maria@email.com");
        Contact saved = contactRepository.save(contact);
        
        contactRepository.deleteById(saved.getId());
        
        Optional<Contact> shouldBeEmpty = contactRepository.findById(saved.getId());
        assertFalse(shouldBeEmpty.isPresent(), "Контакт должен быть удален");
        
        log.info("Контакт с ID {} удален", saved.getId());
    }
    
    @Test
    @Order(7)
    public void testFindByIdNotFound() {
        log.info("Тест: поиск несуществующего ID");
        Optional<Contact> notFound = contactRepository.findById(999L);
        assertFalse(notFound.isPresent(), "Поиск несуществующего ID должен вернуть пустой Optional");
        log.info("Поиск несуществующего контакта работает корректно");
    }
    
    @Test
    @Order(8)
    public void testSaveAll() {
        log.info("Тест: пакетное сохранение");
        List<Contact> contacts = List.of(
            new Contact("Иван", "Иванов", "+7-999-111-11-11", "ivan1@email.com"),
            new Contact("Петр", "Петров", "+7-999-222-22-22", "petr@email.com"),
            new Contact("Сергей", "Сергеев", "+7-999-333-33-33", "sergey@email.com")
        );
        
        List<Contact> saved = contactRepository.saveAll(contacts);
        
        assertEquals(3, saved.size(), "Должно быть сохранено 3 контакта");
        
        List<Contact> allContacts = contactRepository.findAll();
        assertEquals(3, allContacts.size(), "В базе должно быть 3 контакта");
        
        log.info("Пакетное сохранение работает корректно, сохранено {} контактов", saved.size());
    }
}
