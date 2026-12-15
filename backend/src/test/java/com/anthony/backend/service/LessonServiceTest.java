
package com.anthony.backend.service;

import com.anthony.backend.dto.LessonDTO;
import com.anthony.backend.exception.RecordNotFoundException;
import com.anthony.backend.model.Course;
import com.anthony.backend.model.Lesson;
import com.anthony.backend.repository.CourseRepository;
import com.anthony.backend.repository.LessonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private LessonService lessonService;

    private Course createCourse() {
        Course course = new Course();
        course.setId(1L);
        course.setName("Angular");
        return course;
    }

    private LessonDTO createLessonDTO() {
        return new LessonDTO(
                null,
                "Introdução ao Angular",
                "https://youtu.be/abc123"
        );
    }

    @Test
    void shouldCreateLessonWhenCourseExists() {
        Course course = createCourse();

        Lesson savedLesson = new Lesson();
        savedLesson.setId(10L);
        savedLesson.setName("Introdução ao Angular");
        savedLesson.setYoutubeUrl("https://youtu.be/abc123");
        savedLesson.setCourse(course);

        when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        when(lessonRepository.save(any(Lesson.class)))
                .thenReturn(savedLesson);

        LessonDTO result = lessonService.create(1L, createLessonDTO());

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("Introdução ao Angular", result.name());

        verify(lessonRepository).save(any(Lesson.class));
    }

    @Test
    void shouldThrowExceptionWhenCreatingLessonForNonexistentCourse() {
        when(courseRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecordNotFoundException.class,
                () -> lessonService.create(999L, createLessonDTO())
        );

        verify(lessonRepository, never()).save(any(Lesson.class));
    }

    @Test
    void shouldUpdateLessonWhenItExists() {
        Course course = createCourse();

        Lesson lesson = new Lesson();
        lesson.setId(10L);
        lesson.setName("Aula antiga");
        lesson.setYoutubeUrl("https://youtu.be/old123");
        lesson.setCourse(course);

        when(lessonRepository.findByIdAndCourse_Id(10L, 1L))
                .thenReturn(Optional.of(lesson));

        when(lessonRepository.save(any(Lesson.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LessonDTO updateDTO = new LessonDTO(
                10L,
                "Aula atualizada",
                "https://youtu.be/new123"
        );

        LessonDTO result = lessonService.update(1L, 10L, updateDTO);

        assertEquals("Aula atualizada", result.name());
        assertEquals("https://youtu.be/new123", result.youtubeUrl());

        verify(lessonRepository).save(lesson);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonexistentLesson() {
        when(lessonRepository.findByIdAndCourse_Id(999L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                RecordNotFoundException.class,
                () -> lessonService.update(1L, 999L, createLessonDTO())
        );

        verify(lessonRepository, never()).save(any(Lesson.class));
    }
}
