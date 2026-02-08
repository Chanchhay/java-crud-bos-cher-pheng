package mapper;

import model.dto.StudentCreateDto;
import model.dto.StudentResponseDto;
import model.dto.StudentUpdateDto;
import model.entities.Student;

import java.util.Random;
import java.util.UUID;

public class StudentMapper {
    public Student mapFromStudentCreateDtoToStudent(
            StudentCreateDto studentCreateDto
    ){
        Student student = new Student();
        student.setUuid(UUID.randomUUID().toString());
        student.setUserName(studentCreateDto.userName());
        student.setEmail(studentCreateDto.email());
        student.setPassword(studentCreateDto.password());
        student.setProfile(null);
        student.setBirthOfDate(studentCreateDto.birdOfDate());
        return student;
    }
    public StudentResponseDto mapFromStudentToStudentResponseDto(
            Student student
    ){
        return new StudentResponseDto(
                student.getId(),
                student.getUuid(),
                student.getUserName(),
                student.getEmail(),
                student.getProfile(),
                student.getCardId(),
                student.getBirthOfDate()
        );
    }

    public static void applyUpdate(StudentUpdateDto update, Student target) {
        target.setUserName(update.userName());
        target.setEmail(update.email());
        target.setPassword(update.password());
        target.setProfile(update.profile());
        target.setCardId(update.cardId());
        target.setBirthOfDate(update.birdOfDate());
    }
}
