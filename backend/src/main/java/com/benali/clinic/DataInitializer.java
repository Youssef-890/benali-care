package com.benali.clinic;

import com.benali.clinic.model.Doctor;
import com.benali.clinic.model.Specialty;
import com.benali.clinic.repository.DoctorRepository;
import com.benali.clinic.repository.SpecialtyRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(SpecialtyRepository specialtyRepository, DoctorRepository doctorRepository) {
        return args -> {
            if (specialtyRepository.count() > 0) {
                return;
            }
            Specialty cardio = specialtyRepository.save(Specialty.builder().name("Cardiologie").build());
            Specialty derma = specialtyRepository.save(Specialty.builder().name("Dermatologie").build());
            Specialty neuro = specialtyRepository.save(Specialty.builder().name("Neurologie").build());

            doctorRepository.saveAll(List.of(
                    Doctor.builder().firstName("Safia").lastName("Benali").phone("0600000001").specialty(cardio).build(),
                    Doctor.builder().firstName("Mohamed").lastName("Iraqi").phone("0600000002").specialty(derma).build(),
                    Doctor.builder().firstName("Lina").lastName("Seba").phone("0600000003").specialty(neuro).build()
            ));
        };
    }
}
