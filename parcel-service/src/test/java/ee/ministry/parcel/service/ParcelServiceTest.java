package ee.ministry.parcel.service;

import ee.ministry.parcel.dto.ParcelRequest;
import ee.ministry.parcel.exception.DuplicateCadastralNumberException;
import ee.ministry.parcel.exception.ParcelNotFoundException;
import ee.ministry.parcel.model.LandUseType;
import ee.ministry.parcel.model.Parcel;
import ee.ministry.parcel.repository.ParcelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParcelServiceTest {

    @Mock
    private ParcelRepository repository;

    private ParcelService service;

    @BeforeEach
    void setUp() {
        service = new ParcelService(repository);
    }

    @Test
    void createSavesNewParcelWhenCadastralNumberIsUnique() {
        ParcelRequest request = new ParcelRequest(
                "12345:678:9012", new BigDecimal("4.50"), LandUseType.ARABLE, UUID.randomUUID(), "Tartu vald");
        when(repository.existsByCadastralNumber("12345:678:9012")).thenReturn(false);
        when(repository.save(any(Parcel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Parcel result = service.create(request);

        assertThat(result.getCadastralNumber()).isEqualTo("12345:678:9012");
        assertThat(result.getAreaHectares()).isEqualTo(new BigDecimal("4.50"));
        verify(repository).save(any(Parcel.class));
    }

    @Test
    void createThrowsWhenCadastralNumberAlreadyExists() {
        ParcelRequest request = new ParcelRequest(
                "12345:678:9012", new BigDecimal("4.50"), LandUseType.ARABLE, UUID.randomUUID(), "Tartu vald");
        when(repository.existsByCadastralNumber("12345:678:9012")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateCadastralNumberException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void findByIdThrowsWhenParcelDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ParcelNotFoundException.class);
    }
}
