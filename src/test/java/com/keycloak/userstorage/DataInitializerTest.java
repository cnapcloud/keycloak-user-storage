package com.keycloak.userstorage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import com.fasterxml.jackson.core.type.TypeReference;
import com.keycloak.userstorage.config.JacksonConfig;
import com.keycloak.userstorage.model.CredentialData;
import com.keycloak.userstorage.model.User;
import com.keycloak.userstorage.repository.CredentialDataRepository;
import com.keycloak.userstorage.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    private static final String SEED_FILE = "user-data.json";
    private static final long EXISTING_USER_COUNT = 1L;

    @Mock
    private UserRepository userRepository;
    @Mock
    private CredentialDataRepository credentialDataRepository;

    @InjectMocks
    private DataInitializer dataInitializer;

    @Test
    @Tag("AC-001")
    @DisplayName("T-001: given an empty store, when initData, "
            + "then every seed user and its credential is saved")
    void initData_emptyStore_savesEverySeedUserAndCredential() throws IOException {
        int seedUserCount = seedUserCount();

        dataInitializer.initData();

        verify(userRepository, times(seedUserCount)).save(any(User.class));
        verify(credentialDataRepository, times(seedUserCount)).save(any(CredentialData.class));
    }

    @Test
    @Tag("AC-002")
    @DisplayName("T-001: given the store already has users, when initData, then no seed user is saved")
    void initData_storeHasUsers_savesNoSeedUser() {
        when(userRepository.count()).thenReturn(EXISTING_USER_COUNT);

        dataInitializer.initData();

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @Tag("AC-003")
    @DisplayName("T-001: given the store already has users, when initData, "
            + "then no seed credential is added or overwritten")
    void initData_storeHasUsers_savesNoSeedCredential() {
        when(userRepository.count()).thenReturn(EXISTING_USER_COUNT);

        dataInitializer.initData();

        verifyNoInteractions(credentialDataRepository);
    }

    @Test
    @Tag("AC-004")
    @DisplayName("T-001: given the store already has users, when initData, "
            + "then existing users are only counted, never written")
    void initData_storeHasUsers_leavesExistingUsersUntouched() {
        when(userRepository.count()).thenReturn(EXISTING_USER_COUNT);

        dataInitializer.initData();

        verify(userRepository).count();
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    @Tag("AC-005")
    @DisplayName("T-001: given one seed user was deleted and the others remain, when initData, "
            + "then the deleted seed user is not recreated")
    void initData_oneSeedUserDeleted_doesNotRecreateIt() throws IOException {
        when(userRepository.count()).thenReturn((long) seedUserCount() - 1);

        dataInitializer.initData();

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @Tag("AC-007")
    @DisplayName("T-002: given the store already has users, when initData, "
            + "then exactly one INFO log line says the seed load was skipped")
    void initData_storeHasUsers_logsOneInfoLine() {
        Logger initializerLogger = (Logger) LoggerFactory.getLogger(DataInitializer.class);
        ListAppender<ILoggingEvent> logCapture = new ListAppender<>();
        logCapture.start();
        initializerLogger.addAppender(logCapture);
        try {
            when(userRepository.count()).thenReturn(EXISTING_USER_COUNT);

            dataInitializer.initData();

            assertEquals(1, logCapture.list.size());
            assertEquals(Level.INFO, logCapture.list.get(0).getLevel());
        } finally {
            initializerLogger.detachAppender(logCapture);
            logCapture.stop();
        }
    }

    private int seedUserCount() throws IOException {
        try (InputStream seed = getClass().getClassLoader().getResourceAsStream(SEED_FILE)) {
            List<User> users = JacksonConfig.getMapper().readValue(seed, new TypeReference<List<User>>() {});
            return users.size();
        }
    }
}
