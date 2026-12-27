package inpt.master.data.ai.modelregistry.service;

import inpt.master.data.ai.modelregistry.dto.*;
import inpt.master.data.ai.modelregistry.entity.*;
import inpt.master.data.ai.modelregistry.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ListResponse<UserPreview> getAllUsers(int page, int limit) {
        Page<User> result = userRepository.findAllByOrderByRegisterDateDesc(PageUtil.of(page, limit));
        return new ListResponse<>(result.getContent().stream().map(this::toPreview).toList(),
                result.getTotalElements(), page, limit);
    }

    @Transactional(readOnly = true)
    public UserFull getUserById(Long id) {
        return toFull(findUser(id));
    }

    public UserFull createUser(UserCreateRequest request) {
        checkDateOfBirth(request.dateOfBirth());
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is already registered");
        }
        User user = new User();
        user.setTitle(request.title() == null ? "" : request.title());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setOrganization(request.organization());
        user.setDateOfBirth(request.dateOfBirth());
        user.setPhone(request.phone());
        user.setPicture(request.picture());
        user.setLocation(mergeLocation(null, request.location()));
        return toFull(userRepository.save(user));
    }

    public UserFull updateUser(Long id, UserUpdateRequest request) {
        User user = findUser(id);
        checkDateOfBirth(request.dateOfBirth());
        if (request.title() != null) user.setTitle(request.title());
        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.organization() != null) user.setOrganization(request.organization());
        if (request.dateOfBirth() != null) user.setDateOfBirth(request.dateOfBirth());
        if (request.phone() != null) user.setPhone(request.phone());
        if (request.picture() != null) user.setPicture(request.picture());
        if (request.location() != null) user.setLocation(mergeLocation(user.getLocation(), request.location()));
        return toFull(userRepository.save(user));
    }

    /** Supprime aussi (cascade JPA) ses modèles, leurs évaluations et les évaluations qu'il a publiées. */
    public Long deleteUser(Long id) {
        userRepository.delete(findUser(id));
        return id;
    }

    private void checkDateOfBirth(LocalDate d) {
        if (d != null && (d.isBefore(LocalDate.of(1900, 1, 1)) || d.isAfter(LocalDate.now()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "dateOfBirth must be between 1900-01-01 and today");
        }
    }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + id));
    }

    private UserPreview toPreview(User u) {
        return new UserPreview(u.getId().toString(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture());
    }

    private UserFull toFull(User u) {
        Location l = u.getLocation();
        LocationDto dto = l == null ? null
                : new LocationDto(l.getStreet(), l.getCity(), l.getState(), l.getCountry(), l.getTimezone());
        return new UserFull(u.getId().toString(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getEmail(),
                u.getOrganization(), u.getDateOfBirth(), u.getRegisterDate(), u.getPhone(), u.getPicture(), dto);
    }

    /** Fusionne uniquement les champs fournis (mise à jour partielle). */
    private Location mergeLocation(Location existing, LocationDto dto) {
        if (dto == null) return existing;
        Location l = existing == null ? new Location() : existing;
        if (dto.street() != null) l.setStreet(dto.street());
        if (dto.city() != null) l.setCity(dto.city());
        if (dto.state() != null) l.setState(dto.state());
        if (dto.country() != null) l.setCountry(dto.country());
        if (dto.timezone() != null) l.setTimezone(dto.timezone());
        return l;
    }
}
