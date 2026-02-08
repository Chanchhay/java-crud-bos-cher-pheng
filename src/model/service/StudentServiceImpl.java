package model.service;

import mapper.StudentMapper;
import model.dto.StudentCreateDto;
import model.dto.StudentResponseDto;
import model.dto.StudentUpdateDto;
import model.entities.Student;
import model.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

public class StudentServiceImpl
        implements StudentService{
    private final StudentRepository studentRepository
            = new StudentRepository();
    private StudentMapper studentMapper = new StudentMapper();
    @Override
    public StudentResponseDto createStudent(StudentCreateDto studentCreateDto) {
        // must map studentCreateDto to student object
        Student student = studentMapper.mapFromStudentCreateDtoToStudent(
                studentCreateDto
        );
        studentRepository.save(student);
        return studentMapper.mapFromStudentToStudentResponseDto(
                student
        );
    }

    @Override
    public String deleteStudentByUuid(String uuid) {
        int deleted = studentRepository.deleteByUuid(uuid);
        return deleted > 0 ? "1" : "0";
    }

    @Override
    public StudentResponseDto updateStudentByUuid(String uuid, StudentUpdateDto dto) {

        Optional<Student> opt = studentRepository.findByUuid(uuid);
        if (opt.isEmpty()) return null;

        Student student = opt.get();

        // apply updates (blank logic already handled in UI)
        student.setUserName(dto.userName());
        student.setEmail(dto.email());

        if (dto.password() != null) {
            student.setPassword(dto.password()); // keep old if null
        }

        student.setProfile(dto.profile());
        student.setCardId(dto.cardId());
        student.setBirthOfDate(dto.birdOfDate());

        int updated = studentRepository.updateByUuid(student);
        if (updated == 0) return null;

        // return UPDATED student
        return studentMapper.mapFromStudentToStudentResponseDto(student);
    }

    @Override
    public StudentResponseDto searchByUuid(String uuid) {
        return studentRepository.findByUuid(uuid)
                .map(studentMapper::mapFromStudentToStudentResponseDto)
                .orElse(null);
    }
    @Override
    public List<StudentResponseDto> searchStudentByName(String name) {
        return List.of();
    }
    @Override
    public List<StudentResponseDto> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(studentMapper::mapFromStudentToStudentResponseDto)
                .toList();
    }
}
