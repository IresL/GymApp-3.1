package com.gym.gymapp.service;

import com.gym.gymapp.exception.NotFoundException;
import com.gym.gymapp.model.*;
import com.gym.gymapp.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TrainerService {
    private static final Logger log = LoggerFactory.getLogger(TrainerService.class);

    private final TrainerRepository trainerRepository;
    private final TrainingRepository trainingRepository;
    private final TrainingTypeRepository trainingTypeRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final AuthService authService;

    public TrainerService(TrainerRepository trainerRepository,
                          TrainingRepository trainingRepository,
                          TrainingTypeRepository trainingTypeRepository,
                          UserRepository userRepository,
                          UserService userService,
                          AuthService authService) {
        this.trainerRepository = trainerRepository;
        this.trainingRepository = trainingRepository;
        this.trainingTypeRepository = trainingTypeRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.authService = authService;
    }

    public Trainer create(String firstName,
                          String lastName,
                          boolean active,
                          String specializationName) {

        // 1) იჯობს ჯერ ვიპოვოთ ტრენინგის ტიპი
        TrainingType spec = trainingTypeRepository.findByNameIgnoreCase(specializationName)
                .orElseThrow(() -> new NotFoundException("Training type not found: " + specializationName));

        // 2) შევქმნათ user
        UserService.CreatedUser cu = userService.createUser(firstName, lastName, active);

        // 3) ავაგოთ Trainer და მივაბათ user + specialization
        Trainer trainer = new Trainer();
        trainer.setUser(cu.user());
        trainer.setSpecialization(spec);

        // 4) შევინახოთ და დავაბრუნოთ Trainer (არა CreatedUser!)
        return trainerRepository.save(trainer);
    }
    public Trainer createForExistingUser(com.gym.gymapp.model.User user,
                                         boolean active,
                                         String specializationName) {
        if (user == null) throw new IllegalArgumentException("user is null");
        user.setIsActive(active);

        var spec = trainingTypeRepository.findByNameIgnoreCase(specializationName)
                .orElseThrow(() -> new com.gym.gymapp.exception.NotFoundException(
                        "Training type not found: " + specializationName));

        var trainer = new com.gym.gymapp.model.Trainer();
        trainer.setUser(user);
        trainer.setSpecialization(spec);
        return trainerRepository.save(trainer);
    }

    @Transactional(readOnly = true)
    public Optional<Trainer> getByUsername(String username) {
        return trainerRepository.findByUser_UsernameIgnoreCase(username);
    }

    public Trainer update(String authUser, String authPass, String username, String specializationOrNull) {
        authService.requireAuth(authUser, authPass);

        Trainer tr = trainerRepository.findByUser_UsernameIgnoreCase(username)
                .orElseThrow(() -> new NotFoundException("Trainer not found: " + username));

        if (specializationOrNull != null) {
            TrainingType type = trainingTypeRepository.findByNameIgnoreCase(specializationOrNull)
                    .orElseThrow(() -> new NotFoundException("TrainingType not found: " + specializationOrNull));
            tr.setSpecialization(type);
        }

        trainerRepository.save(tr);
        log.info("Updated trainer username={}", username);
        return tr;
    }

    public void setActive(String authUser, String authPass, String username, boolean active) {
        authService.requireAuth(authUser, authPass);
        if (active) userService.activate(username); else userService.deactivate(username);
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainings(String authUser, String authPass,
                                       String trainerUsername,
                                       LocalDate from, LocalDate to, String traineeNameLike) {
        authService.requireAuth(authUser, authPass);
        return trainingRepository.findByTrainerUsernameWithFilters(trainerUsername, from, to, traineeNameLike);
    }
}
