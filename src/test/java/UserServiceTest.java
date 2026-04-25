import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.entity.User;
import org.example.exception.UserNotFoundException;
import org.example.repository.UserRepository;
import org.example.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserCreateRequest createRequest;
    private User userEntity;

    @BeforeEach
    void setUp() {
        createRequest = new UserCreateRequest("Иван", "ivan@example.com", 25);
        userEntity = new User(createRequest.name(), createRequest.email(), createRequest.age());
        userEntity.setId(1L);
    }

    @Test
    void create() {
        when(userRepository.save(any(User.class))).thenReturn(userEntity);
        UserResponse response = userService.create(createRequest);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Иван", response.name());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getById() {
        when(userRepository.findById(1L)).thenReturn(userEntity);
        UserResponse response = userService.getById(1L);

        assertNotNull(response);
        assertEquals("ivan@example.com", response.email());
        verify(userRepository).findById(1L);
    }

    @Test
    void getById_notFound_throwsUserNotFoundException() {
        when(userRepository.findById(99L)).thenReturn(null);
        assertThrows(UserNotFoundException.class, () -> userService.getById(99L));
        verify(userRepository).findById(99L);
    }

    @Test
    void getAll() {
        when(userRepository.findAll()).thenReturn(List.of(userEntity));
        List<UserResponse> list = userService.getAll();

        assertEquals(1, list.size());
        assertEquals("Иван", list.get(0).name());
        verify(userRepository).findAll();
    }

    @Test
    void update() {
        when(userRepository.findById(1L)).thenReturn(userEntity);
        when(userRepository.update(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserUpdateRequest updateReq = new UserUpdateRequest(1L, "Пётр", null, null);
        UserResponse response = userService.update(updateReq);

        assertEquals("Пётр", response.name());
        assertEquals("ivan@example.com", response.email());
        verify(userRepository).findById(1L);
        verify(userRepository).update(any(User.class));
    }

    @Test
    void delete() {
        when(userRepository.findById(1L)).thenReturn(userEntity);
        doNothing().when(userRepository).delete(1L);

        userService.delete(1L);
        verify(userRepository).findById(1L);
        verify(userRepository).delete(1L);
    }
}
