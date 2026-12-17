package com.unfi.codechallenges.cars.service;

import com.unfi.codechallenges.cars.dto.CarDto;
import com.unfi.codechallenges.cars.entity.Car;
import com.unfi.codechallenges.cars.exception.CarNotFoundException;
import com.unfi.codechallenges.cars.repository.CarRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    public CarDto createCar(CarDto car) {
        var newCar = new Car(car.getMake(), car.getModel(), car.getYear(), car.getVin());
        log.info("Creating car");
        var createdCar = carRepository.save(newCar);
        log.info("Created car with id: {}", createdCar.getId());
        return mapToDto(createdCar);
    }

    public CarDto update(CarDto car) {
        var foundCar = carRepository.findById(car.getId())
                .filter(existingCar ->
                        Boolean.TRUE.equals(existingCar.getIsActive()))
                .orElseThrow(() ->
                        new CarNotFoundException("Car not found with id: " + car.getId()));
            foundCar.setMake(car.getMake());
            foundCar.setModel(car.getModel());
            foundCar.setYear(car.getYear());
            foundCar.setVin(car.getVin());
            var updatedCar = carRepository.save(foundCar);
            return mapToDto(updatedCar);
    }

    public void delete(Long carId) {
        var foundCar = carRepository.findById(carId)
                .filter(car -> Boolean.TRUE.equals(car.getIsActive()))
                .orElseThrow(() ->
                        new CarNotFoundException("Car not found with id: " + carId));
        log.info("Soft deleting car with id: {}", carId);
        foundCar.setIsActive(false);
        carRepository.save(foundCar);
    }

    public List<CarDto> getAll() {
        return carRepository.findAllByIsActiveTrue()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    private CarDto mapToDto(Car car) {
        return CarDto.builder()
                .id(car.getId())
                .make(car.getMake())
                .model(car.getModel())
                .year(car.getYear())
                .vin(car.getVin())
                .build();
    }
}
