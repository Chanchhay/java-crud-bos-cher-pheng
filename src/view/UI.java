package view;

import controller.StudentController;
import model.dto.StudentCreateDto;
import model.dto.StudentResponseDto;
import model.dto.StudentUpdateDto;
import org.nocrala.tools.texttablefmt.BorderStyle;
import org.nocrala.tools.texttablefmt.CellStyle;
import org.nocrala.tools.texttablefmt.Table;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

import static view.inputValidator.InputValidator.*;

public class UI {
    private static final StudentController studentController
            = new StudentController();
    private final Scanner sc = new Scanner(System.in);

    private static StudentCreateDto createStudentUI() {
        System.out.println("[+] Create Student");

        String name = readRequiredText("[+] Insert name: ");
        String email = readEmail();
        String password = readRequiredText("[+] Insert password: ");
        LocalDate birth = readDateRequired();

        return new StudentCreateDto(name, email, password, birth);
    }

    private static void updateStudentUI() {
        String uuid = readRequiredText("[+] Insert UUID: ");

        StudentResponseDto old = studentController.getByUuid(uuid);
        if (old == null) {
            System.out.println("❌ Student not found.");
            pressEnter();
            return;
        }

        System.out.println("Leave blank to keep old value");

        String userName = readLine("[+] New name (" + old.userName() + "): ").trim();
        if (userName.isEmpty()) userName = old.userName();

        String email = readLine("[+] New email (" + old.email() + "): ").trim();
        if (email.isEmpty()) email = old.email();
        else if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            System.out.println("❌ Invalid email. Keeping old.");
            email = old.email();
        }

        String password = readLine("[+] New password (blank = keep old): ").trim();
        if (password.isEmpty()) password = null;

        String profile = readLine("[+] New profile (blank = null): ").trim();
        if (profile.isEmpty()) profile = null;

        String cardId = readLine("[+] New cardId (blank = null): ").trim();
        if (cardId.isEmpty()) cardId = null;

        LocalDate birth = readDateOptional(old.birthOfDate());

        StudentUpdateDto dto = new StudentUpdateDto(
                userName, email, password, profile, cardId, birth
        );

        studentController.updateByUuid(uuid, dto);
        System.out.println("Update successfully...");
        pressEnter();
    }

    private static void deleteStudentUI() {
        String uuid = readRequiredText("[+] Insert UUID: ");
        if (Objects.equals(studentController.deleteByUuid(uuid), "1")) {
            System.out.println("Student deleted successfully...");
        } else System.out.println("Student not found...");
        pressEnter();
    }

    private static void tableDisplay(List<StudentResponseDto> students) {
        Table table = new Table(7, BorderStyle.CLASSIC);
        String[] columns = {"ID", "UUID", "NAME", "EMAIL", "PROFILE", "CARD_ID", "BIRTH_OF_DATE"};
        for (String col : columns) {
            table.addCell(col, new CellStyle(CellStyle.HorizontalAlign.center));
        }
        // add data
        for (StudentResponseDto s : students) {
            table.addCell(String.valueOf(s.id()), new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.uuid(), new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.userName(), new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.email(), new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.profile(), new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.cardId(), new CellStyle(CellStyle.HorizontalAlign.center));
            table.addCell(s.birthOfDate().toString(), new CellStyle(CellStyle.HorizontalAlign.center));
        }
        System.out.println(table.render());
    }

    private static void menu() {
        System.out.println("""
                ============== Student Management ===============
                1. Create Student
                2. Search Student by UUID
                3. Delete Student by UUID
                4. Update Student by UUID
                5. View All Students
                0. Exit
                """);
    }

    private static void pressEnterToContinue() {
        System.out.print(">> Press Enter to continue...");
        new Scanner(System.in).nextLine();
    }

    public static void getUI() {
        while (true) {
            menu();
            switch (readOption()) {
                case 1 -> {
                    StudentResponseDto s = studentController.createNewStudent(createStudentUI());
                    pressEnter();
                }
                case 2 -> {
                    String uuid = readRequiredText("[+] Insert UUID: ");
                    StudentResponseDto s = studentController.getByUuid(uuid);
                    if (s == null) {
                        System.out.println("❌ Student not found.");
                        pressEnter();
                        break;
                    }
                    tableDisplay(List.of(studentController.getByUuid(uuid)));
                    pressEnter();
                }
                case 3 -> deleteStudentUI();
                case 4 -> updateStudentUI();
                case 5 -> {
                    tableDisplay(studentController.getAllStudents());
                    pressEnter();
                }
                case 0 -> System.exit(0);
                default -> System.out.println("❌ Invalid option.");
            }
        }
    }
}
