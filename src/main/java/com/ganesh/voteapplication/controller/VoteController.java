package com.ganesh.voteapplication.controller;

import com.ganesh.voteapplication.dto.VoteDTO;
import com.ganesh.voteapplication.models.Vote;
import com.ganesh.voteapplication.service.IVoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/votes")
@RequiredArgsConstructor
public class VoteController {

    private final IVoteService voteService;

    @PostMapping
    @PreAuthorize("hasRole('CREATOR')")
    public ResponseEntity<VoteDTO> createVote(@RequestBody @Valid  VoteDTO voteDTO){
        VoteDTO vote = this.voteService.createVote(voteDTO);
        return new ResponseEntity<>(vote, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("(hasRole('USER') or hasRole('ADMIN')) and hasAuthority('VOTE_VIEW')")
    public ResponseEntity<VoteDTO> getVoteById(@PathVariable(value = "id") Long id){
        VoteDTO vote = this.voteService.getVoteById(id);
        return new ResponseEntity<>(vote, HttpStatus.OK);
    }
}
