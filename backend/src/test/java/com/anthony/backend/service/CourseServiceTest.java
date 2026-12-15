
package com.anthony.backend.service;

import com.anthony.backend.dto.CourseDTO;
import com.anthony.backend.enums.Category;
import com.anthony.backend.exception.RecordNotFoundException;
import com.anthony.backend.model.Course;
import com.anthony.backend.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private Course createCourse() {
        Course course = new Course();
        course.setId(1L);
        course.setName("Angular");
        course.setCategory(Category.FRONTEND);
        return course;
    }

    private CourseDTO createCourseDTO() {
        return new CourseDTO(
                null,
                "Angular",
                "Front-end",
                List.of()
        );
    }

    @Test
    void shouldListCourses() {
        Course course = createCourse();

        when(courseRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(course)));

        var result = courseService.list(0, 10);

        assertEquals(1, result.content().size());
        assertEquals("Angular", result.content().get(0).name());
        assertEquals(1, result.totalElements());
    }

    @Test
    void shouldCreateCourse() {
        Course savedCourse = createCourse();

        when(courseRepository.save(any(Course.class)))
                .thenReturn(savedCourse);

        CourseDTO result = courseService.create(createCourseDTO());

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Angular", result.name());

        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void shouldFindCourseWhenItExists() {
        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(createCourse()));

        CourseDTO result = courseService.findById(1L);

        assertEquals(1L, result.id());
        assertEquals("Angular", result.name());
    }

    @Test
    void shouldThrowExceptionWhenFindingNonexistentCourse() {
        when(courseRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecordNotFoundException.class,
                () -> courseService.findById(999L)
        );
    }

    @Test
    void shouldUpdateCourseWhenItExists() {
        Course course = createCourse();

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        when(courseRepository.save(any(Course.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CourseDTO updateDTO = new CourseDTO(
                1L,
                "Angular atualizado",
                "Front-end",
                List.of()
        );

        CourseDTO result = courseService.update(1L, updateDTO);

        assertEquals("Angular atualizado", result.name());

        verify(courseRepository).save(course);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentCourse() {
        when(courseRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecordNotFoundException.class,
                () -> courseService.update(999L, createCourseDTO())
        );

        verify(courseRepository, never()).save(any(Course.class));
    }

    @Test
    void shouldDeleteCourseWhenItExists() {
        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(createCourse()));

        courseService.delete(1L);

        verify(courseRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonexistentCourse() {
        when(courseRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecordNotFoundException.class,
                () -> courseService.delete(999L)
        );

        verify(courseRepository, never()).deleteById(999L);
    }
}
