package com.cardemo.service;

import com.cardemo.model.SecUserData;
import com.cardemo.repository.SecUserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock SecUserRepository secUserRepository;
    @InjectMocks UserService userService;

    @Test void testFindByUserId() {
        SecUserData user = new SecUserData();
        user.setSecUsrId("ADMIN01");
        user.setSecUsrType("A");
        when(secUserRepository.findById("ADMIN01")).thenReturn(Optional.of(user));
        Optional<SecUserData> result = userService.findByUserId("ADMIN01");
        assertTrue(result.isPresent());
        assertEquals("A", result.get().getSecUsrType());
    }

    @Test void testFindByUserIdNotFound() {
        when(secUserRepository.findById("NOBODY")).thenReturn(Optional.empty());
        assertFalse(userService.findByUserId("NOBODY").isPresent());
    }

    @Test void testSave() {
        SecUserData user = new SecUserData();
        when(secUserRepository.save(user)).thenReturn(user);
        assertNotNull(userService.save(user));
        verify(secUserRepository).save(user);
    }

    @Test void testFindAll() {
        when(secUserRepository.findAll()).thenReturn(List.of(new SecUserData(), new SecUserData()));
        assertEquals(2, userService.findAll().size());
    }

    @Test void testDelete() {
        userService.delete("ADMIN01");
        verify(secUserRepository).deleteById("ADMIN01");
    }
}
