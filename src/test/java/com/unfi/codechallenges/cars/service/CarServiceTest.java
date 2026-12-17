package com.unfi.codechallenges.cars.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.unfi.codechallenges.cars.dto.CarDto;
import com.unfi.codechallenges.cars.entity.Car;
import com.unfi.codechallenges.cars.exception.CarNotFoundException;
import com.unfi.codechallenges.cars.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @InjectMocks
    private CarService carService;

    private CarDto carDto;
    private Car car;

    @BeforeEach
    void setUp() {

        carDto = CarDto.builder()
                .id(1L)
                .make("Audi")
                .model("S4")
                .year("2020")
                .vin("VIN123456")
                .build();

        car = new Car("Audi", "S4", "2020");
        car.setId(1L);
        car.setVin("VIN123456");
        car.setIsActive(true);
    }

    @Test
    void testCreateCarSuccessfully() {

        when(carRepository.save(any(Car.class)))
                .thenAnswer(invocation -> {
                    Car savedCar = invocation.getArgument(0);
                    savedCar.setId(1L);
                    return savedCar;
                });

        CarDto result = carService.createCar(carDto);

        assertNotNull(result);
        assertEquals("Audi", result.getMake());
        assertEquals("S4", result.getModel());
        assertEquals("2020", result.getYear());
        assertEquals("VIN123456", result.getVin());

        verify(carRepository, times(1)).save(any(Car.class));
    }

    @Test
    void testCreateCarSavesAllFieldsIncludingVin() {

        when(carRepository.save(any(Car.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        carService.createCar(carDto);

        ArgumentCaptor<Car> captor =
                ArgumentCaptor.forClass(Car.class);

        verify(carRepository).save(captor.capture());

        Car savedCar = captor.getValue();

        assertEquals("Audi", savedCar.getMake());
        assertEquals("S4", savedCar.getModel());
        assertEquals("2020", savedCar.getYear());
        assertEquals("VIN123456", savedCar.getVin());
    }

    @Test
    void testUpdateCarSuccessfully() {

        CarDto updateDto = CarDto.builder()
                .id(1L)
                .make("BMW")
                .model("X5")
                .year("2024")
                .vin("VIN789456")
                .build();

        when(carRepository.findById(1L))
                .thenReturn(Optional.of(car));

        when(carRepository.save(any(Car.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CarDto result = carService.update(updateDto);

        assertNotNull(result);
        assertEquals("BMW", result.getMake());
        assertEquals("X5", result.getModel());
        assertEquals("2024", result.getYear());
        assertEquals("VIN789456", result.getVin());

        verify(carRepository).findById(1L);
        verify(carRepository).save(car);
    }

    @Test
    void testUpdateCarNotFound() {

        when(carRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(CarNotFoundException.class,
                () -> carService.update(carDto));

        verify(carRepository).findById(1L);
        verify(carRepository, never()).save(any(Car.class));
    }

    @Test
    void testUpdateCarPreservesActiveStatus() {

        when(carRepository.findById(1L))
                .thenReturn(Optional.of(car));

        when(carRepository.save(any(Car.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        carService.update(carDto);

        assertTrue(car.getIsActive());

        verify(carRepository).save(car);
    }

    @Test
    void testDeleteCarSuccessfully() {

        when(carRepository.findById(1L))
                .thenReturn(Optional.of(car));

        carService.delete(1L);

        assertFalse(car.getIsActive());

        verify(carRepository).findById(1L);
        verify(carRepository).save(car);
    }

    @Test
    void testDeleteCarNotFound() {

        when(carRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(CarNotFoundException.class,
                () -> carService.delete(1L));

        verify(carRepository).findById(1L);
        verify(carRepository, never()).save(any(Car.class));
    }

    @Test
    void testGetAllCarsSuccessfully() {

        Car secondCar = new Car("BMW", "X5", "2024");
        secondCar.setId(2L);
        secondCar.setVin("VIN789456");
        secondCar.setIsActive(true);

        when(carRepository.findAllByIsActiveTrue())
                .thenReturn(List.of(car, secondCar));

        List<CarDto> result = carService.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals("Audi", result.get(0).getMake());
        assertEquals("BMW", result.get(1).getMake());

        verify(carRepository).findAllByIsActiveTrue();
    }

    @Test
    void testGetAllCarsWhenNoCarsAvailable() {

        when(carRepository.findAllByIsActiveTrue())
                .thenReturn(List.of());

        List<CarDto> result = carService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(carRepository).findAllByIsActiveTrue();
    }

    @Test
    void testUpdateInactiveCarNotFound() {
        car.setIsActive(false);

        when(carRepository.findById(1L))
                .thenReturn(Optional.of(car));

        assertThrows(CarNotFoundException.class,
                () -> carService.update(carDto));

        verify(carRepository, never()).save(any(Car.class));
    }
}