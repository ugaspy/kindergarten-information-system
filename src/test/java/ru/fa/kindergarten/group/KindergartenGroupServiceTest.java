package ru.fa.kindergarten.group;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.fa.kindergarten.child.ChildRepository;
import ru.fa.kindergarten.common.ConflictException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for kindergarten group business rules. */
@ExtendWith(MockitoExtension.class)
class KindergartenGroupServiceTest {
    @Mock KindergartenGroupRepository groupRepository;
    @Mock ChildRepository childRepository;
    @InjectMocks KindergartenGroupService service;

    @Test
    void createGroupWithTrimmedUniqueName() {
        KindergartenGroupRequest request = new KindergartenGroupRequest("  Солнышко  ", 3, 4, 25);
        when(groupRepository.existsByNameIgnoreCase("Солнышко")).thenReturn(false);
        when(groupRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        KindergartenGroup saved = service.create(request);

        assertEquals("Солнышко", saved.getName());
        assertEquals(25, saved.getCapacity());
    }

    @Test
    void rejectDuplicateGroupName() {
        KindergartenGroupRequest request = new KindergartenGroupRequest("Солнышко", 3, 4, 25);
        when(groupRepository.existsByNameIgnoreCase("Солнышко")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request));
        verify(groupRepository, never()).save(any());
    }

    @Test
    void rejectDeletingNonEmptyGroup() {
        KindergartenGroup group = new KindergartenGroup("Солнышко", 3, 4, 25);
        when(groupRepository.findById(5L)).thenReturn(Optional.of(group));
        when(childRepository.countByGroupId(5L)).thenReturn(3L);

        assertThrows(ConflictException.class, () -> service.delete(5L));
        verify(groupRepository, never()).delete(any());
    }

    @Test
    void deleteEmptyGroup() {
        KindergartenGroup group = new KindergartenGroup("Солнышко", 3, 4, 25);
        when(groupRepository.findById(5L)).thenReturn(Optional.of(group));
        when(childRepository.countByGroupId(5L)).thenReturn(0L);

        service.delete(5L);

        verify(groupRepository).delete(group);
    }
}
