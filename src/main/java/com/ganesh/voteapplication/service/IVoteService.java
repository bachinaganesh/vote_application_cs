package com.ganesh.voteapplication.service;

import com.ganesh.voteapplication.dto.VoteDTO;

public interface IVoteService {

    VoteDTO createVote(VoteDTO voteDTO);
    VoteDTO getVoteById(Long id);
}
