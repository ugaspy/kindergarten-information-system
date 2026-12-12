package ru.fa.kindergarten.child;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ru.fa.kindergarten.common.ResourceNotFoundException;
import ru.fa.kindergarten.group.KindergartenGroupRepository;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for child business operations. */
@ExtendWith(MockitoExtension.class)
class ChildServiceTest {
    @Mock ChildRepository childRepository;
    @Mock KindergartenGroupRepository groupRepository;
    @InjectMocks ChildService service;

    @Test
    void defaultsToLastNameAndClampsPageBounds() {
        service.findAll(" ", -1, 200, null, Sort.Direction.ASC);
        verify(childRepository).findAll(PageRequest.of(0, 100, Sort.by("lastName")));
    }

    @Test
    void searchesTrimmedNameWithAllowedSort() {
        service.findAll(" Соколов ", 1, 0, "birthDate", Sort.Direction.DESC);
        verify(childRepository).findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                "Соколов", "Соколов", PageRequest.of(1, 1, Sort.by(Sort.Direction.DESC, "birthDate")));
    }

    @Test
    void replacesUnknownSortWithLastName() {
        service.findAll("", 0, 20, "unknown", Sort.Direction.ASC);
        verify(childRepository).findAll(PageRequest.of(0, 20, Sort.by("lastName")));
    }

    @Test
    void deleteExistingChild() {
        when(childRepository.existsById(7L)).thenReturn(true);
        service.delete(7L);
        verify(childRepository).deleteById(7L);
    }

    @Test
    void rejectDeletingMissingChild() {
        when(childRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.delete(99L));
    }
}

