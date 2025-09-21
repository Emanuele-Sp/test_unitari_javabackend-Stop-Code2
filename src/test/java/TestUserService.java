import com.example.usermanagement.exception.UserAlreadyExistsException;
import com.example.usermanagement.exception.UserNotFoundException;

import com.example.usermanagement.model.User;
import com.example.usermanagement.repository.UserRepository;
import com.example.usermanagement.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testing per i metodi della classe UserService")

public class TestUserService {

    private UserRepository userRepository;
    private UserService service;

    @BeforeEach
    public void setUp() {
        userRepository = new UserRepository();
        service = new UserService(userRepository);
    }

    @Test
    @DisplayName("Test per la creazione di un utente --> metodo CreateUser")
    public void testCreateUser() {

        String testName = "Bill";
        String testMail = "bill.gates@test.com";
        User testUser = service.createUser(testName, testMail);
        System.out.println(testUser);

        // Test input non validi
        assertAll(
                // Username e email vuoti
                () -> assertThrows(IllegalArgumentException.class, () -> service.createUser(null, null)),

                // Username scritto e email vuoto
                () -> assertThrows(IllegalArgumentException.class, () -> service.createUser(testUser.getUsername(), null)),

                // Username vuoto e email scritto senza la @
                () -> assertThrows(IllegalArgumentException.class, () -> service.createUser(testUser.getUsername(), "bill.gatesgmail.com")),

                // Username vuoto e email scritto bene
                () -> assertThrows(IllegalArgumentException.class, () -> service.createUser(null, testUser.getEmail()))
        );

        // Test dati corretti
        assertDoesNotThrow(() -> service.createUser("Anna", "anna.verdi@gmail.com"));

        // Test se viene creato uno User con lo stesso nome di uno gia esistente
        assertThrows(UserAlreadyExistsException.class, () -> service.createUser(testUser.getUsername(), testUser.getEmail()));

        // se viene creato uno User con la stessa Email non viene lanciata nessuna eccezione
        // essendo la mail univoca questo deve essere modificato
        assertDoesNotThrow(() -> service.createUser("Giovanni", testUser.getEmail()));
    }

    @Test
    @DisplayName("Test per la ricerca di un User tramite l'ID --> metodo GetUserById")
    public void testGetUserById() {
        String testName = "Bill";
        String testMail = "bill.gates@test.com";
        User testUser = service.createUser(testName, testMail);
        System.out.println(testUser);

        // Test se inserisco un ID esistente
        assertDoesNotThrow(() -> service.getUserById(1L));

        // Test se cerco un nome non presente tra gli User
        Optional<User> foundUser = userRepository.findByUsername("Snake");
        assertFalse(foundUser.isPresent());

        // Test se cerco un nome presente tra gli User
        foundUser = userRepository.findByUsername("Bill");
        assertTrue(foundUser.isPresent());

        // Test degli input non validi
        assertAll(
                // ID nullo
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUserById(null)),

                // ID minori di 1
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUserById(-1L)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUserById(-5L)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUserById(0L))
        );
    }

    @Test
    @DisplayName("Test per l'eliminazione di un utente tramite ID --> metodo DeleteUser")
    public void testDeleteUser() {

        String testName = "Bill";
        String testMail = "bill.gates@test.com";
        User testUser = service.createUser(testName, testMail);
        System.out.println(testUser);

        // Test ID nullo
        assertThrows(IllegalArgumentException.class, () -> service.getUserById(null));

        // Test ID negativo
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUserById(-1L)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUserById(-5L)),
                () -> assertThrows(IllegalArgumentException.class, () -> service.getUserById(0L))
        );

        // Test ID non trovato
        assertThrows(UserNotFoundException.class, () -> service.deleteUser(3L));

        // Test User con ID è stato trovato
        assertTrue(userRepository.findById(testUser.getId()).isPresent(), "L'utente è stato trovato");
        assertTrue(userRepository.findById(1L).isPresent(), "L'utente è stato trovato");
        System.out.println(testUser.getId());

        // Test eliminazione tramite ID
        userRepository.deleteById(testUser.getId());
        assertFalse(userRepository.findById(testUser.getId()).isPresent(), "L'utente è stato eliminato von successo!");
        assertFalse(userRepository.findById(1L).isPresent(), "L'utente è stato eliminato von successo!");
    }
}
