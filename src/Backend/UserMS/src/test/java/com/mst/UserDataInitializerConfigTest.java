package com.mst;

import com.mst.config.UserDataInitializerConfig;
import com.mst.model.Role;
import com.mst.model.User;
import com.mst.repo.RoleRepo;
import com.mst.repo.UserRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDataInitializerConfigTest {
    @Mock
    private UserRepo userRepo;

    @Mock
    private RoleRepo roleRepo;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final UserDataInitializerConfig initializer = new UserDataInitializerConfig();

    @Test
    void createsAdminUsingSuppliedCredentials() throws Exception {
        String bootstrapPassword = UUID.randomUUID().toString();
        Role role = new Role();
        role.setRole("read");
        when(roleRepo.findAllByOrderById()).thenReturn(List.of(role));

        initializer.initAdmin(userRepo, roleRepo, encoder, bootstrapPassword, "tester@example.invalid").run();

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userRepo).save(savedUser.capture());
        User admin = savedUser.getValue();
        assertEquals("admin", admin.getUsername());
        assertEquals("tester@example.invalid", admin.getEmail());
        assertTrue(encoder.matches(bootstrapPassword, admin.getPassword()));
        assertEquals(Set.of(role), admin.getRoles());
    }

    @Test
    void requiresPasswordWhenAdminDoesNotExist() {
        var runner = initializer.initAdmin(userRepo, roleRepo, encoder, "", "");

        IllegalStateException error = assertThrows(IllegalStateException.class, runner::run);

        assertTrue(error.getMessage().contains("ADMIN_BOOTSTRAP_PASSWORD"));
        verify(userRepo, never()).save(any());
    }

    @Test
    void keepsExistingAdminPasswordAndEmail() throws Exception {
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("original@example.invalid");
        String existingHash = encoder.encode(UUID.randomUUID().toString());
        admin.setPassword(existingHash);
        when(userRepo.findByUsername("admin")).thenReturn(Optional.of(admin));

        initializer.initAdmin(userRepo, roleRepo, encoder, "", "").run();

        verify(userRepo).save(admin);
        assertEquals(existingHash, admin.getPassword());
        assertEquals("original@example.invalid", admin.getEmail());
    }
}
