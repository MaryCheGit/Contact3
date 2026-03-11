package com.example.contact_manager;

import com.example.contact_manager.config.AppConfig;
import com.example.contact_manager.dao.ContactRepository;
import com.example.contact_manager.model.Contact;
import com.example.contact_manager.service.ContactService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = AppConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@Transactional
public class ContactServiceTests {
    
    private static final Logger log = LoggerFactory.getLogger(ContactServiceTests.class);
    
    @Autowired
    private ContactService contactService;
    
    @Autowired
    private ContactRepository contactRepository;
    
    private Path tempFile;
    
    @BeforeEach
    public void setUp() throws IOException {
        log.debug("Подготовка к тесту: очистка БД и создание временного файла");
        contactRepository.deleteAll();
        tempFile = Files.createTempFile("contacts", ".csv");
        log.debug("Временный файл создан: {}", tempFile);
    }
    
    @AfterEach
    public void tearDown() throws IOException {
        log.debug("Удаление временного файла после теста");
        Files.deleteIfExists(tempFile);
    }
    
    @Test
    @Order(1)
    public void testLoadContactsFromCsv() throws IOException {
        log.info("Тест: загрузка контактов из CSV");
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile.toFile()))) {
            writer.write("Иван Иванов,+71234567890,iivanov@gmail.com\n");
            writer.write("Петр Петров,+79876543221,ppetrov@mail.ru\n");
            writer.write("Сидор Сидоров,+71112223344,ssidorov@yandex.ru\n");
        }
        
        int count = contactService.loadContactsFromCsv(tempFile.toString());
        
        assertEquals(3, count, "Должно быть загружено 3 контакта");
        
        List<Contact> contacts = contactService.getAllContacts();
        assertEquals(3, contacts.size(), "В базе должно быть 3 контакта");
        
        log.info("Успешно загружено {} контактов", count);
    }
    
    @Test
    @Order(2)
    public void testLoadContactsFromCsvWithHeader() throws IOException {
        log.info("Тест: загрузка CSV с заголовком");
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile.toFile()))) {
            writer.write("Имя Фамилия,Телефон,Email\n");
            writer.write("Иван Иванов,+71234567890,iivanov@gmail.com\n");
            writer.write("Петр Петров,+79876543221,ppetrov@mail.ru\n");
        }
        
        int count = contactService.loadContactsFromCsv(tempFile.toString());
        
        assertEquals(2, count, "Должно быть загружено 2 контакта");
        
        List<Contact> contacts = contactService.getAllContacts();
        assertEquals(2, contacts.size());
        
        log.info("Заголовок успешно пропущен, загружено {} контактов", count);
    }
    
    @Test
    @Order(3)
    public void testLoadContactsFromCsvWithQuotes() throws IOException {
        log.info("Тест: загрузка CSV с кавычками");
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile.toFile()))) {
            writer.write("\"Иван Иванов\",\"+71234567890\",\"iivanov@gmail.com\"\n");
            writer.write("\"Петр Петров\",\"+79876543221\",\"ppetrov@mail.ru\"\n");
        }
        
        int count = contactService.loadContactsFromCsv(tempFile.toString());
        
        assertEquals(2, count, "Должно быть загружено 2 контакта");
        
        List<Contact> contacts = contactService.getAllContacts();
        Contact contact = contacts.get(0);
        assertEquals("Иван", contact.getFirstName());
        assertEquals("Иванов", contact.getLastName());
        assertEquals("+71234567890", contact.getPhoneNumber());
        
        log.info("Кавычки успешно обработаны, загружено {} контактов", count);
    }
    
    @Test
    @Order(4)
    public void testLoadLargeBatch() throws IOException {
        log.info("Тест: загрузка большого количества контактов (пакетная вставка)");
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile.toFile()))) {
            for (int i = 0; i < 2500; i++) {
                writer.write(String.format("Иван%d Иванов,+7123456%04d,iivanov%d@gmail.com\n", i, i, i));
            }
        }
        
        int count = contactService.loadContactsFromCsv(tempFile.toString());
        
        assertEquals(2500, count, "Должно быть загружено 2500 контактов");
        
        List<Contact> contacts = contactService.getAllContacts();
        assertEquals(2500, contacts.size(), "В базе должно быть 2500 контактов");
        
        log.info("Пакетная загрузка выполнена успешно: {} контактов", count);
    }
    
    @Test
    @Order(5)
    public void testGetAllContacts() throws IOException {
        log.info("Тест: получение всех контактов");
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile.toFile()))) {
            writer.write("Иван Иванов,+71234567890,iivanov@gmail.com\n");
            writer.write("Петр Петров,+79876543221,ppetrov@mail.ru\n");
        }
        
        contactService.loadContactsFromCsv(tempFile.toString());
        
        List<Contact> contacts = contactService.getAllContacts();
        assertEquals(2, contacts.size());
        
        log.info("Метод getAllContacts работает корректно, найдено {} контактов", contacts.size());
    }
}