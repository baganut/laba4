package com.concert.catalog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final EquipmentRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(Equipment.builder()
                    .id("eq-101")
                    .name("Moving Head Beam 230W")
                    .category("LIGHT")
                    .description("Поворотный световой прибор")
                    .dailyRate(4500)
                    .currency("RUB")
                    .active(true)
                    .build());

            repository.save(Equipment.builder()
                    .id("eq-201")
                    .name("Line Array Speaker 12\"")
                    .category("SOUND")
                    .description("Линейный массив")
                    .dailyRate(7800)
                    .currency("RUB")
                    .active(true)
                    .build());

            repository.save(Equipment.builder()
                    .id("eq-301")
                    .name("LED Screen P3.9 2x1m")
                    .category("SCREENS")
                    .description("Светодиодный экран")
                    .dailyRate(12000)
                    .currency("RUB")
                    .active(true)
                    .build());

            log.info("Каталог заполнен тестовыми данными (3 позиции)");
        }
    }
}
