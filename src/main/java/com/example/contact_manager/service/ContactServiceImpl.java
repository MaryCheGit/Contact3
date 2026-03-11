package com.example.contact_manager.service;

import com.example.contact_manager.dao.ContactRepository;
import com.example.contact_manager.model.Contact;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ContactServiceImpl implements ContactService {
    
    private static final Logger log = LoggerFactory.getLogger(ContactServiceImpl.class);
    
    private final ContactRepository contactRepository;
    
    @Autowired
    public ContactServiceImpl(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }
    
    @Override
    @Transactional
    public int loadContactsFromCsv(String filePath) throws IOException {
        List<Contact> batch = new ArrayList<>();
        int batchSize = 1000;
        int totalCount = 0;
        int lineNumber = 0;
        
        log.info("Начало загрузки файла: {}", filePath);
        long startTime = System.currentTimeMillis();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                if (lineNumber == 1 && line.toLowerCase().contains("имя") && 
                    line.toLowerCase().contains("телефон")) {
                    log.debug("Пропущен заголовок: {}", line);
                    continue;
                }
                
                Contact contact = parseCsvLine(line);
                if (contact != null) {
                    batch.add(contact);
                    totalCount++;
                    
                    if (batch.size() >= batchSize) {
                        contactRepository.saveAll(batch);
                        log.info("Загружено {} контактов...", totalCount);
                        batch.clear();
                    }
                } else {
                    log.warn("Ошибка парсинга строки {}: {}", lineNumber, line);
                }
            }
            
            if (!batch.isEmpty()) {
                contactRepository.saveAll(batch);
                log.info("Загружено {} контактов (финал)", totalCount);
            }
            
            long endTime = System.currentTimeMillis();
            double seconds = (endTime - startTime) / 1000.0;
            log.info("Загрузка завершена. Всего контактов: {}, время: {:.2f} сек", totalCount, seconds);
            
        } catch (IOException e) {
            log.error("Ошибка при чтении файла {}: {}", filePath, e.getMessage(), e);
            throw e;
        }
        
        return totalCount;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Contact> getAllContacts() {
        log.debug("Запрос всех контактов");
        List<Contact> contacts = contactRepository.findAll();
        log.info("Найдено контактов: {}", contacts.size());
        return contacts;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Contact getContactById(Long id) {
        log.debug("Поиск контакта по ID: {}", id);
        Optional<Contact> optional = contactRepository.findById(id);
        if (optional.isPresent()) {
            log.info("Контакт с ID {} найден", id);
            return optional.get();
        } else {
            log.warn("Контакт с ID {} не найден", id);
            return null;
        }
    }
    
    @Override
    @Transactional
    public Contact saveContact(Contact contact) {
        log.info("Сохранение контакта: {} {}", contact.getFirstName(), contact.getLastName());
        Contact saved = contactRepository.save(contact);
        log.debug("Сохранен контакт с ID: {}", saved.getId());
        return saved;
    }
    
    @Override
    @Transactional
    public boolean updatePhoneNumber(Long id, String phoneNumber) {
        log.info("Обновление телефона для контакта ID: {}", id);
        int updated = contactRepository.updatePhoneNumber(id, phoneNumber);
        if (updated > 0) {
            log.info("Телефон обновлен для контакта ID: {}", id);
            return true;
        } else {
            log.warn("Контакт с ID {} не найден, телефон не обновлен", id);
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean updateEmail(Long id, String email) {
        log.info("Обновление email для контакта ID: {}", id);
        int updated = contactRepository.updateEmail(id, email);
        if (updated > 0) {
            log.info("Email обновлен для контакта ID: {}", id);
            return true;
        } else {
            log.warn("Контакт с ID {} не найден, email не обновлен", id);
            return false;
        }
    }
    
    @Override
    @Transactional
    public boolean deleteContact(Long id) {
        log.info("Удаление контакта ID: {}", id);
        if (contactRepository.existsById(id)) {
            contactRepository.deleteById(id);
            log.info("Контакт с ID {} удален", id);
            return true;
        } else {
            log.warn("Контакт с ID {} не найден, удаление невозможно", id);
            return false;
        }
    }
    
    private Contact parseCsvLine(String line) {
        try {
            String[] parts = line.split(",");
            
            if (parts.length < 3) {
                log.debug("Строка содержит меньше 3 частей: {}", line);
                return null;
            }
            
            String fullName = parts[0].trim().replace("\"", "");
            String phone = parts[1].trim().replace("\"", "");
            String email = parts[2].trim().replace("\"", "");
            
            String firstName;
            String lastName;
            
            String[] nameParts = fullName.split(" ");
            if (nameParts.length >= 2) {
                firstName = nameParts[0];
                lastName = String.join(" ", java.util.Arrays.copyOfRange(nameParts, 1, nameParts.length));
            } else {
                firstName = fullName;
                lastName = "";
            }
            
            return new Contact(firstName, lastName, phone, email);
            
        } catch (Exception e) {
            log.error("Ошибка парсинга строки: {}", line, e);
            return null;
        }
    }
}