package com.ganesh.voteapplication.service.impl;

import com.ganesh.voteapplication.dto.VoteDTO;
import com.ganesh.voteapplication.exceptions.ResourceNotFoundException;
import com.ganesh.voteapplication.models.User;
import com.ganesh.voteapplication.models.Vote;
import com.ganesh.voteapplication.repository.VoteRepository;
import com.ganesh.voteapplication.service.IVoteService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class VoteServiceImpl implements IVoteService {

    private final VoteRepository voteRepository;
    private final ModelMapper modelMapper;

    @Override
    public VoteDTO createVote(VoteDTO voteDTO) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Vote vote = modelMapper.map(voteDTO, Vote.class);
        assert user != null;
        vote.setEmail(user.getEmail());
        Vote createdVote = voteRepository.save(vote);
        return modelMapper.map(createdVote, VoteDTO.class);
    }

    @Override
    public VoteDTO getVoteById(Long id) {
        Vote vote = this.voteRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Vote not found with an id : "+id));
        return modelMapper.map(vote, VoteDTO.class);
    }
}
