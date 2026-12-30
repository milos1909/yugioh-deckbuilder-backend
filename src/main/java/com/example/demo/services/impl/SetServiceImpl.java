package com.example.demo.services.impl;

import com.example.demo.dto.set.SetDetailsResponse;
import com.example.demo.mappers.SetMapper;
import com.example.demo.repositories.SetCardRepository;
import com.example.demo.repositories.SetRepository;
import com.example.demo.services.SetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SetServiceImpl implements SetService {
    private final SetRepository setRepository;
    private final SetCardRepository setCardRepository;

    @Override
    @Transactional(readOnly = true)
    public SetDetailsResponse findByName(String setName) {
        var set = setRepository.findBySetName(setName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Set not found."));
        return SetMapper.toDetails(set, setCardRepository.findBySetId(set.getId()));
    }
}
