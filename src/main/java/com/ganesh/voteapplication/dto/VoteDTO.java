package com.ganesh.voteapplication.dto;

import com.ganesh.voteapplication.enums.Party;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VoteDTO {
    private Long id;
    @NotBlank(message = "Name must be required")
    private String name;
    @NotNull
    private Party party;

}
