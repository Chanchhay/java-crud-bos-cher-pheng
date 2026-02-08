package model.dto;

import java.time.LocalDate;

public record StudentResponseDto(
         Integer id,
         String uuid,
         String userName,
         String email,
         String profile,
         String cardId,
         LocalDate birthOfDate
) { }
